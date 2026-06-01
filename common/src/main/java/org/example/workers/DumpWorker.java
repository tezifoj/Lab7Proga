package org.example.workers;

import org.example.dataBaseUtility.*;
import org.example.models.Worker;
import org.example.utility.Console;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

public class DumpWorker {

    private final DBConnector dbConnector;
    private final Console console;
    private final PropertyManager propertyManager;
    private final DBUserManager dbUserManager;
    private final DBWorkerManager dbWorkerManager;

    public DumpWorker(DBConnector dbConnector, PropertyManager propertyManager, Console console) {
        this.dbConnector = dbConnector;
        this.propertyManager = propertyManager;
        this.console = console;
        this.dbUserManager = new DBUserManager(dbConnector);
        this.dbWorkerManager = new DBWorkerManager(dbConnector);
    }

    public boolean initTables() {
        try {
            if (!dbConnector.init()) {
                console.printError("Не удалось подключиться к БД");
                return false;
            }
            return true;
        } catch (Exception e) {
            console.printError("Ошибка инициализации: " + e.getMessage());
            return false;
        }
    }

    public List<DBWorkerManager.WorkerAndUserID> selectWorkersWithUsers() {
        return dbWorkerManager.select();
    }

    public boolean insertWorker(Worker worker, long userID) {
        return dbWorkerManager.insert(worker, userID);
    }

    public boolean updateWorker(Worker worker) {
        return dbWorkerManager.update(worker);
    }

    public boolean removeWorker(long id) {
        return dbWorkerManager.remove(id);
    }

    public boolean clearAllWorkers() {
        return dbWorkerManager.clearAll();
    }

    public LinkedList<User> selectAllUsers() {
        return dbUserManager.select();
    }

    public boolean insertUser(User user) {
        return dbUserManager.insert(user);
    }

    public boolean updateUser(User user) {
        return dbUserManager.update(user);
    }

    public LinkedList<String> selectFunctionsByRole(String role) {
        return dbUserManager.selectFunctionality(role);
    }

    public boolean insertFunctionality(String role, String[] functions) {
        return dbUserManager.insertFunctionality(role, functions);
    }

    public boolean removeFunctionality(String role, String[] functions) {
        return dbUserManager.removeFunctionality(role, functions);
    }
}