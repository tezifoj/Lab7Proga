package org.example;

import org.example.network.Answer;
import org.example.network.Container;
import org.example.network.NetworkUtils;
import org.example.utility.Console;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ClientConnector {

    private static final ExecutorService CHUNK_SENDING_POOL = Executors.newFixedThreadPool(4);

    private DatagramChannel channel;
    private final InetSocketAddress serverAddress;
    private final Console console;
    private volatile boolean connected = false;

    public ClientConnector(String host, int port, Console console) {
        this.serverAddress = new InetSocketAddress(host, port);
        this.console = console;
    }

    public void init() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            channel = DatagramChannel.open();
            channel.configureBlocking(false);
            channel.connect(serverAddress);
            channel.socket().setSendBufferSize(65536 * 2);
            channel.socket().setReceiveBufferSize(65536 * 2);
            connected = true;
            System.out.println("Клиентский канал успешно инициализирован.");
        } catch (IOException e) {
            connected = false;
            console.printError("Не удалось инициализировать канал: " + e.getMessage());
        }
    }

    public Answer send(Container container) {
        if (!connected || channel == null || !channel.isOpen()) {
            init();
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {

            oos.writeObject(container);
            byte[] data = baos.toByteArray();
            List<byte[]> chunks = NetworkUtils.split(data);

            for (int i = 0; i < chunks.size(); i++) {
                byte[] chunk = chunks.get(i);
                ByteBuffer buf = ByteBuffer.wrap(chunk);
                int attempts = 0;
                while (attempts < 10 && buf.hasRemaining()) {
                    int sent = channel.write(buf);
                    if (sent == 0) {
                        Thread.sleep(5);
                        attempts++;
                    } else {
                        attempts = 0;
                    }
                }
                if (buf.hasRemaining()) {
                    throw new IOException("Не удалось отправить чанк " + i);
                }
                if (i < chunks.size() - 1) {
                    Thread.sleep(8);
                }
            }

            return receiveResponse();

        } catch (Exception e) {
            return new Answer("Ошибка сети: " + e.getMessage(), false);
        }
    }

    private Answer receiveResponse() {
        List<byte[]> respChunks = new ArrayList<>();
        ByteBuffer recvBuf = ByteBuffer.allocate(65507);
        long start = System.currentTimeMillis();
        final long TIMEOUT = 30000;

        try {
            while (System.currentTimeMillis() - start < TIMEOUT) {
                recvBuf.clear();
                int read = channel.read(recvBuf);
                if (read > 0) {
                    recvBuf.flip();
                    byte[] received = new byte[read];
                    recvBuf.get(received);
                    respChunks.add(received);
                    if (read < 16000) {
                        break;
                    }
                } else {
                    Thread.sleep(5);
                }
            }

            if (respChunks.isEmpty()) {
                return new Answer("Сервер не ответил", false);
            }

            byte[] fullResp = NetworkUtils.assemble(respChunks);
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(fullResp))) {
                Container respContainer = (Container) ois.readObject();
                if (respContainer == null || respContainer.getAnswer() == null) {
                    return new Answer("Сервер вернул некорректный ответ", false);
                }
                return respContainer.getAnswer();
            }
        } catch (Exception e) {
            return new Answer("Ошибка получения ответа: " + e.getMessage(), false);
        }
    }

    public void sendAsync(Container container, ResponseCallback callback) {
        CHUNK_SENDING_POOL.submit(() -> {
            Answer answer = send(container);
            if (callback != null) {
                callback.onResponse(answer);
            }
        });
    }

    public SocketAddress getAddress() {
        try {
            return channel.getLocalAddress();
        } catch (IOException e) {
            return null;
        }
    }

    public void close() {
        connected = false;
        if (channel != null && channel.isOpen()) {
            try {
                channel.close();
            } catch (IOException e) {
                console.printError("Ошибка закрытия канала: " + e.getMessage());
            }
        }
        CHUNK_SENDING_POOL.shutdown();
        try {
            CHUNK_SENDING_POOL.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public interface ResponseCallback {
        void onResponse(Answer answer);
    }
}