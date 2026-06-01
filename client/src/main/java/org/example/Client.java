package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.network.CommandTypes;
import org.example.network.Container;
import org.example.utility.Console;
import org.example.workers.Ask;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class Client {

    private static final ExecutorService SENDING_POOL = Executors.newFixedThreadPool(4);
    private static final ExecutorService RESPONSE_POOL = Executors.newFixedThreadPool(2);

    private final ClientConnector connector;
    private final Console console;
    private final List<String> scriptStack = new ArrayList<>();
    private int lengthRecursion = -1;
    private final AtomicBoolean running = new AtomicBoolean(true);

    private String currentLogin = null;
    private String currentPassword = null;

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public Client(Console console) {
        this.connector = new ClientConnector("localhost", 6789, console);
        this.console = console;
    }

    public void start() {
        connector.init();
        console.println("Клиент инициализирован. Подключение к серверу...");
    }

    public void interactiveMode() {
        start();

        console.println("Container UID: " +
                java.io.ObjectStreamClass.lookup(Container.class).getSerialVersionUID());

        console.reset();
        console.println("Подключено к серверу.");
        console.println("Для авторизации: login login:password");
        console.println("Для регистрации: create_user login:password");
        console.println("Введите 'help' для списка команд");
        console.println("Введите 'exit' для выхода");

        while (running.get()) {
            try {
                console.prompt();
                String line = console.readln();

                if (line == null) {
                    Thread.sleep(100);
                    continue;
                }

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] userCommand = line.split("\\s+", 2);
                if (userCommand.length == 1) {
                    userCommand = new String[]{userCommand[0], ""};
                }

                final String[] finalUserCommand = userCommand;

                if (userCommand[0].equalsIgnoreCase("exit")) {
                    console.println("Завершение работы клиента...");
                    running.set(false);
                    break;
                }

                if (userCommand[0].equalsIgnoreCase("help")) {
                    showHelp();
                    continue;
                }

                boolean interactiveCommand =
                        userCommand[0].equalsIgnoreCase("add") ||
                                userCommand[0].equalsIgnoreCase("update") ||
                                userCommand[0].equalsIgnoreCase("add_if_min");

                if (interactiveCommand) {
                    try {
                        Answer commandAnswer = executeCommand(finalUserCommand);

                        if (commandAnswer.code()) {
                            console.println(commandAnswer.message());
                        } else {
                            console.printError(commandAnswer.message());
                        }

                    } catch (Exception e) {
                        console.printError("Ошибка выполнения: " + e.getMessage());
                    }

                } else {

                    SENDING_POOL.submit(() -> {
                        try {
                            Answer commandAnswer = executeCommand(finalUserCommand);

                            RESPONSE_POOL.submit(() -> {
                                if (commandAnswer.code()) {
                                    console.println(commandAnswer.message());
                                } else {
                                    console.printError(commandAnswer.message());
                                }
                                console.prompt();
                            });

                        } catch (Exception e) {
                            console.printError("Ошибка выполнения: " + e.getMessage());
                        }
                    });
                }

            } catch (Exception e) {
                if (running.get()) {
                    console.printError("Ошибка ввода: " + e.getMessage());
                }
            }
        }

        shutdown();
    }

    private void showHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("Доступные команды:\n");
        sb.append("  help - вывести справку\n");
        sb.append("  login login:password - авторизация\n");
        sb.append("  create_user login:password - регистрация\n");
        sb.append("  show - показать все элементы\n");
        sb.append("  add - добавить элемент\n");
        sb.append("  add_if_min - добавить элемент, если salary меньше минимального\n");
        sb.append("  clear - очистить коллекцию\n");
        sb.append("  exit - выход\n");
        sb.append("  filter_greater_than_status status - фильтр по статусу\n");
        sb.append("  group_counting_by_organization - группировка по организациям\n");
        sb.append("  info - информация о коллекции\n");
        sb.append("  print_field_descending_salary - вывести зарплаты по убыванию\n");
        sb.append("  remove_by_id id - удалить по ID\n");
        sb.append("  remove_greater - удалить элементы, превышающие заданный\n");
        sb.append("  shuffle - перемешать элементы\n");
        sb.append("  update id - обновить элемент\n");
        console.println(sb.toString());
    }

    private Answer executeCommand(String[] request) {
        if (request[0].isEmpty()) {
            return new Answer("Команда не распознана", false);
        }

        if (request[0].equalsIgnoreCase("execute_script")) {
            if (request.length < 2 || request[1].isEmpty()) {
                return new Answer("Укажите путь к файлу скрипта", false);
            }
            return scriptMode(request[1]);
        }

        if (request[0].equalsIgnoreCase("create_user")) {
            if (request.length < 2 || request[1].isEmpty()) {
                return new Answer("Укажите login:password", false);
            }
            String[] parts = request[1].split(":", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат! Ожидается: login:password", false);
            }
            String login = parts[0].trim();
            String password = parts[1].trim();
            if (login.isEmpty() || password.isEmpty()) {
                return new Answer("Логин и пароль не могут быть пустыми!", false);
            }
            return connector.send(new Container(CommandTypes.UserCreate, request[1], login, password));
        }

        if (request[0].equalsIgnoreCase("login")) {
            if (request.length < 2 || request[1].isEmpty()) {
                return new Answer("Укажите login:password", false);
            }
            String[] parts = request[1].split(":", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат! Ожидается: login:password", false);
            }
            currentLogin = parts[0].trim();
            currentPassword = parts[1].trim();
            if (currentLogin.isEmpty() || currentPassword.isEmpty()) {
                return new Answer("Логин и пароль не могут быть пустыми!", false);
            }
            return connector.send(new Container(CommandTypes.Login, request[1], currentLogin, currentPassword));
        }

        CommandTypes commandType = CommandTypes.getByString(request[0]);

        if (commandType == null) {
            return new Answer("Команда \"" + request[0] + "\" не найдена. Используйте 'help'", false);
        }

        if (currentLogin == null) {
            return new Answer("Для выполнения команды необходимо авторизоваться! Используйте 'login login:password'", false);
        }

        if (commandType == CommandTypes.Add || commandType == CommandTypes.Update || commandType == CommandTypes.AddIfMin) {
            try {
                int tempId = 0;
                if (commandType == CommandTypes.Update) {
                    if (request.length < 2 || request[1].isEmpty()) {
                        return new Answer("Укажите ID для обновления", false);
                    }
                    tempId = Integer.parseInt(request[1]);
                }

                String prompt = commandType == CommandTypes.Add ? "Добавление нового работника:" :
                        (commandType == CommandTypes.AddIfMin ? "Добавление (если salary минимальный):" :
                                "Изменение работника с ID " + tempId + ":");

                console.println(prompt);
                Worker worker = Ask.askWorker(console, tempId);
                if (worker == null) {
                    return new Answer("Создание работника отменено", false);
                }

                worker.setId(null);

                String json = mapper.writeValueAsString(worker);

                if (commandType == CommandTypes.Update) {
                    return connector.send(new Container(commandType, tempId + " " + json, currentLogin, currentPassword));
                } else {
                    return connector.send(new Container(commandType, json, currentLogin, currentPassword));
                }

            } catch (Ask.AskBreak e) {
                return new Answer("Операция отменена", false);
            } catch (Exception e) {
                e.printStackTrace();
                return new Answer("Ошибка: " + e.getMessage(), false);
            }
        }

        String message = (request.length > 1 && !request[1].isEmpty()) ? request[1] : "";

        if (message.isEmpty()) {
            return connector.send(new Container(commandType, currentLogin, currentPassword));
        } else {
            return connector.send(new Container(commandType, message, currentLogin, currentPassword));
        }
    }

    private boolean checkRecursion(String argument, Scanner scriptScanner) {
        int recStart = -1;
        int i = 0;
        for (String script : scriptStack) {
            i++;
            if (argument.equals(script)) {
                if (recStart < 0) recStart = i;
                if (lengthRecursion < 0) {
                    console.selectConsoleScanner();
                    console.println("Обнаружена рекурсия! Введите максимальную глубину рекурсии (0..500)");
                    while (lengthRecursion < 0 || lengthRecursion > 500) {
                        try {
                            console.print("> ");
                            lengthRecursion = Integer.parseInt(console.readln().trim());
                            if (lengthRecursion < 0 || lengthRecursion > 500) {
                                console.println("Некорректное значение");
                            }
                        } catch (NumberFormatException e) {
                            console.println("Некорректное значение");
                        }
                    }
                    console.selectFileScanner(scriptScanner);
                }
                if (i > recStart + lengthRecursion || i > 500) return false;
            }
        }
        return true;
    }

    private Answer scriptMode(String argument) {
        StringBuilder executionOutput = new StringBuilder();
        if (!new File(argument).exists()) {
            return new Answer("Файл не существует!", false);
        }
        if (!Files.isReadable(Paths.get(argument))) {
            return new Answer("Прав для чтения нет!", false);
        }
        scriptStack.add(argument);

        try (Scanner scriptScanner = new Scanner(new File(argument))) {
            Answer commandStatus = null;
            String[] userCommand = null;
            if (!scriptScanner.hasNext()) {
                throw new NoSuchElementException();
            }
            console.selectFileScanner(scriptScanner);

            do {
                String line = console.readln();
                while (console.canReadln() && (line == null || line.trim().isEmpty())) {
                    line = console.readln();
                }
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;

                userCommand = line.split("\\s+", 2);
                if (userCommand.length == 1) {
                    userCommand = new String[]{userCommand[0], ""};
                } else {
                    userCommand[1] = userCommand[1].trim();
                }
                executionOutput.append(console.getPrompt())
                        .append(String.join(" ", userCommand)).append("\n");

                boolean needLaunch = true;
                if (userCommand[0].equals("execute_script")) {
                    needLaunch = checkRecursion(userCommand[1], scriptScanner);
                }
                commandStatus = needLaunch ? executeCommand(userCommand) :
                        new Answer("Превышена максимальная глубина рекурсии", false);

                if (userCommand[0].equals("execute_script")) {
                    console.selectFileScanner(scriptScanner);
                }
                executionOutput.append(commandStatus.message()).append("\n");
            } while (commandStatus.code() && !commandStatus.message().equals("exit") && console.canReadln());

            console.selectConsoleScanner();
            if (commandStatus != null && !commandStatus.code() &&
                    !(userCommand != null && userCommand[0].equals("execute_script") && !userCommand[1].isEmpty())) {
                executionOutput.append("Проверьте скрипт на корректность введенных данных!\n");
            }
            boolean success = commandStatus != null && commandStatus.code();
            return new Answer(executionOutput.toString().trim(), success);

        } catch (FileNotFoundException exception) {
            return new Answer("Файл со скриптом не найден!", false);
        } catch (NoSuchElementException exception) {
            return new Answer("Файл со скриптом пуст!", false);
        } catch (IllegalStateException exception) {
            console.printError("Непредвиденная ошибка!");
            System.exit(0);
        } finally {
            scriptStack.remove(scriptStack.size() - 1);
        }
        return new Answer("Непредвиденная ошибка!", false);
    }

    private void shutdown() {
        running.set(false);
        SENDING_POOL.shutdown();
        RESPONSE_POOL.shutdown();
        try {
            SENDING_POOL.awaitTermination(3, TimeUnit.SECONDS);
            RESPONSE_POOL.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        connector.close();
        console.println("Клиент завершил работу.");
    }
}