package org.example;

import org.example.network.Answer;
import org.example.network.Container;
import org.example.network.NetworkUtils;
import org.example.utility.Console;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ServerConnector {
    private DatagramSocket socket;
    private final int port;
    private static final int LAST_CHUNK_THRESHOLD = 16000;

    public ServerConnector(int port) {
        this.port = port;
    }

    public Answer startPolling() {
        if (port < 0 || port > 65535) {
            return new Answer("Ошибка: неверный порт", false);
        }
        try {
            socket = new DatagramSocket(port);
            socket.setSoTimeout(5000);
            socket.setReceiveBufferSize(65536 * 4);
            socket.setSendBufferSize(65536 * 2);
            return new Answer("Сервер запущен на порту " + port, true);
        } catch (SocketException e) {
            return new Answer("Ошибка запуска: " + e.getMessage(), false);
        }
    }

    public Container getRequest() {
        List<byte[]> chunks = new ArrayList<>();
        byte[] buffer = new byte[65507];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

        try {
            socket.receive(packet);
            InetAddress clientAddress = packet.getAddress();
            int clientPort = packet.getPort();

            byte[] firstChunk = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), 0, firstChunk, 0, packet.getLength());
            chunks.add(firstChunk);

            if (packet.getLength() < LAST_CHUNK_THRESHOLD) {
                return deserialize(chunks, clientAddress, clientPort);
            }

            socket.setSoTimeout(90);
            while (true) {
                try {
                    packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    byte[] extra = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), 0, extra, 0, packet.getLength());
                    chunks.add(extra);
                    if (packet.getLength() < LAST_CHUNK_THRESHOLD) {
                        break;
                    }
                } catch (SocketTimeoutException e) {
                    break;
                }
            }
            socket.setSoTimeout(5000);
            return deserialize(chunks, clientAddress, clientPort);

        } catch (SocketTimeoutException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private Container deserialize(List<byte[]> chunks, InetAddress address, int port) {
        if (chunks.isEmpty()) return null;
        byte[] fullData = NetworkUtils.assemble(chunks);
        if (fullData.length == 0) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(fullData))) {
            Container container = (Container) ois.readObject();
            container.setClientAddress(address);
            container.setClientPort(port);
            return container;
        } catch (Exception e) {
            return null;
        }
    }

    public void sendPacket(Answer answer, InetAddress clientAddress, int clientPort) {
        if (answer == null || clientAddress == null || clientPort == 0) return;
        sendPacket(new Container(answer), clientAddress, clientPort);
    }

    public void sendPacket(Container container, InetAddress clientAddress, int clientPort) {
        if (container == null || clientAddress == null || clientPort == 0) return;

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(container);
            byte[] data = baos.toByteArray();
            List<byte[]> chunks = NetworkUtils.split(data);

            for (byte[] chunk : chunks) {
                DatagramPacket packet = new DatagramPacket(chunk, chunk.length, clientAddress, clientPort);
                socket.send(packet);
            }
        } catch (IOException e) {

        }
    }

    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}