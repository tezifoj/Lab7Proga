package org.example;

import org.example.commands.Command;
import org.example.dataBaseUtility.*;
import org.example.network.Answer;
import org.example.network.CommandTypes;
import org.example.network.Container;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;
import org.example.workers.CommandWorker;

import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;

public class Server {

    private static final ForkJoinPool READING_POOL = new ForkJoinPool(Runtime.getRuntime().availableProcessors());
    private static final ExecutorService PROCESSING_POOL = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);
    private static final ExecutorService SENDING_POOL = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    private final CommandWorker commandWorker;
    private final CollectionWorker collectionWorker;
    private final Console console;
    private final UserService userService;
    private ServerConnector connector;
    private volatile boolean running = true;

    public Server(CommandWorker commandWorker, CollectionWorker collectionWorker, Console console, UserService userService) {
        this.commandWorker = commandWorker;
        this.collectionWorker = collectionWorker;
        this.console = console;
        this.userService = userService;
    }

    public Answer launchCommand(CommandTypes command, String arguments, User user) {
        if (command == null) {
            return new Answer("Неверная команда", false);
        }
        try {
            String commandName = command.getCommandName();
            Command cmd = commandWorker.getCommand(commandName);
            if (cmd == null) {
                return new Answer("Команда '" + commandName + "' не найдена", false);
            }
            commandWorker.addToHistory(commandName);
            return cmd.execute(arguments, null, user);
        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка выполнения: " + e.getMessage(), false);
        }
    }

    public Answer launchCommand(CommandTypes command, User user) {
        return launchCommand(command, "", user);
    }

    private Answer processContainer(Container container) {
        if (container == null) {
            return new Answer("Нет данных для обработки", true);
        }

        if (container.getCommand() == null) {
            return new Answer("Подключение установлено!", true);
        }

        CommandTypes cmd = container.getCommand();

        // ✅ КОМАНДЫ, КОТОРЫЕ НЕ ТРЕБУЮТ АВТОРИЗАЦИЮ
        if (cmd == CommandTypes.UserCreate || cmd == CommandTypes.Login) {
            if (container.getMessage() != null) {
                return launchCommand(cmd, container.getMessage(), null);
            }
            return launchCommand(cmd, null);
        }

        // ✅ ОСТАЛЬНЫЕ КОМАНДЫ ТРЕБУЮТ АВТОРИЗАЦИЮ
        if (container.getLogin() == null || container.getLogin().isEmpty()) {
            return new Answer("Не авторизован!", false);
        }

        User user = userService.getUser(container.getLogin());
        if (user == null) {
            return new Answer("Пользователь не найден!", false);
        }

        boolean auth = userService.loginUser(container.getLogin(), container.getPassword());
        if (!auth) {
            return new Answer("Неверный пароль!", false);
        }

        if (container.getMessage() != null) {
            return launchCommand(cmd, container.getMessage(), user);
        }
        return launchCommand(cmd, user);
    }

    public void launchAsync(Container container, InetAddress clientAddress, int clientPort) {
        PROCESSING_POOL.submit(() -> {
            try {
                Answer answer = processContainer(container);
                SENDING_POOL.submit(() -> {
                    connector.sendPacket(answer, clientAddress, clientPort);
                });
            } catch (Exception e) {
                console.printError("Ошибка обработки: " + e.getMessage());
                SENDING_POOL.submit(() -> {
                    connector.sendPacket(new Answer("Ошибка сервера: " + e.getMessage(), false), clientAddress, clientPort);
                });
            }
        });
    }

    public void run(int port) {
        connector = new ServerConnector(port);
        Answer startAns = connector.startPolling();
        if (!startAns.code()) {
            console.printError(startAns.message());
            return;
        }

        new ConsoleInputThread(console, collectionWorker).start();

        console.println("Сервер запущен на порту " + port);

        while (running) {
            try {
                Container request = connector.getRequest();
                if (request != null && request.getClientAddress() != null) {
                    launchAsync(request, request.getClientAddress(), request.getClientPort());
                } else {
                    Thread.sleep(5);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                if (running) {
                    console.printError("Ошибка приема запроса: " + e.getMessage());
                }
            }
        }

        shutdown();
    }

    public void shutdown() {
        running = false;
        READING_POOL.shutdown();
        PROCESSING_POOL.shutdown();
        SENDING_POOL.shutdown();

        try {
            READING_POOL.awaitTermination(10, TimeUnit.SECONDS);
            PROCESSING_POOL.awaitTermination(10, TimeUnit.SECONDS);
            SENDING_POOL.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (connector != null) {
            connector.close();
        }
        console.println("Сервер остановлен.");
    }
}