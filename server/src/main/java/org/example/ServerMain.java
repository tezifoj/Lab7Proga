package org.example;

import org.example.commands.*;
import org.example.dataBaseUtility.DBConnector;
import org.example.dataBaseUtility.PropertyManager;
import org.example.dataBaseUtility.UserService;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;
import org.example.workers.CommandWorker;
import org.example.workers.DumpWorker;

public class ServerMain {
    public static void main(String[] args) {
        Console console = new Console();

        console.println("Загрузка конфигурации...");
        PropertyManager propertyManager = new PropertyManager("prop.ini", console);
        if (!propertyManager.readConf()) {
            console.printError("Не удалось загрузить конфигурацию!");
            System.exit(1);
        }

        String dbUrl = propertyManager.getProperty("DB_URL", "jdbc:postgresql://localhost:5432/students");
        String dbUser = propertyManager.getProperty("DB_USER", "s501880");
        String dbPassword = propertyManager.getProperty("DB_PASSWORD", "");

        console.println("Подключение к базе данных: " + dbUrl);
        DBConnector dbConnector = new DBConnector(dbUrl, dbUser, dbPassword, console);

        DumpWorker dumpWorker = new DumpWorker(dbConnector, propertyManager, console);
        if (!dumpWorker.initTables()) {
            console.printError("Ошибка инициализации таблиц в БД!");
            System.exit(1);
        }

        UserService userService = new UserService(dumpWorker);
        if (!userService.init()) {
            console.printError("Ошибка загрузки пользователей!");
            System.exit(1);
        }
        console.println("Загружено " + userService.getUsers().length + " пользователей");

        CollectionWorker collectionWorker = new CollectionWorker(dumpWorker, userService);
        collectionWorker.init();
        console.println("Загружено " + collectionWorker.getCollection().size() + " работников из БД");

        CommandWorker commandWorker = new CommandWorker();

        commandWorker.register("create_user", new UserCreate(userService));
        commandWorker.register("login", new UserLogin(userService));
        commandWorker.register("user_add_functionality", new UserAddFunctionality(userService, commandWorker));
        commandWorker.register("user_remove_functionality", new UserRemoveFunctionality(userService, commandWorker));
        commandWorker.register("user_set_role", new UserSetRole(userService));

        commandWorker.register("add", new Add(console, collectionWorker));
        commandWorker.register("show", new Show(console, collectionWorker));
        commandWorker.register("update", new Update(console, collectionWorker));
        commandWorker.register("remove_by_id", new RemoveById(console, collectionWorker));
        commandWorker.register("remove_greater", new RemoveGreater(console, collectionWorker));
        commandWorker.register("clear", new Clear(collectionWorker));
        commandWorker.register("info", new Info(console, collectionWorker));
        commandWorker.register("shuffle", new Shuffle(console, collectionWorker));
        commandWorker.register("add_if_min", new AddIfMin(console, collectionWorker));
        commandWorker.register("group_counting_by_organization", new GroupCountingByOrganization(console, collectionWorker));
        commandWorker.register("filter_greater_than_status", new FilterGreaterThanStatus(console, collectionWorker));
        commandWorker.register("print_field_descending_salary", new PrintFieldDescendingSalary(console, collectionWorker));
        commandWorker.register("save", new Save(console, collectionWorker));

        int port = propertyManager.getProperty("PORT", 6789);
        console.println("Сервер запускается на порту: " + port);
        console.println("База данных: " + dbUrl);
        console.println("Коллекция: " + collectionWorker.getCollection().size() + " элементов");

        Server server = new Server(commandWorker, collectionWorker, console, userService);
        server.run(port);
    }
}