package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.Ask;
import org.example.workers.CollectionWorker;

import java.util.Vector;

import static java.lang.Math.toIntExact;

public class RemoveGreater extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public RemoveGreater(Console console, CollectionWorker collectionWorker) {
        super("remove_greater {element}", "Удалить из коллекции все элементы, превышающие заданный", "REMOVE");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        try {
            if (arguments != null && !arguments.isEmpty()) {
                return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
            }

            if (user == null) {
                return new Answer("Вы не авторизованы!", false);
            }

            Vector<Worker> collection = collectionWorker.getCollectionAsVector();

            if (collection.isEmpty()) {
                return new Answer("Коллекция пуста! Нечего удалять.", false);
            }

            console.println("Создание эталонного работника для сравнения:");
            console.println("(Все работники с salary больше чем у этого будут удалены)");

            Worker referenceWorker = Ask.askWorker(console, 0);

            if (referenceWorker == null) {
                return new Answer("Поля работника не валидны! Работник не создан!", false);
            }

            Double referenceSalary = referenceWorker.getSalary();

            Vector<Worker> toRemove = new Vector<>();

            for (Worker worker : collection) {
                Double workerSalary = worker.getSalary();
                boolean isGreater = false;

                if (referenceSalary == null && workerSalary == null) {
                    isGreater = false;
                } else if (referenceSalary == null) {
                    isGreater = true;
                } else if (workerSalary == null) {
                    isGreater = false;
                } else {
                    isGreater = workerSalary > referenceSalary;
                }

                if (isGreater) {
                    toRemove.add(worker);
                }
            }

            int removedCount = 0;
            for (Worker worker : toRemove) {
                if (collectionWorker.remove(worker.getId(), user)) {
                    removedCount++;
                }
            }

            collectionWorker.update();

            if (removedCount == 0) {
                return new Answer("Нет работников с salary больше чем у эталонного ("
                        + (referenceSalary != null ? referenceSalary : "null") + ")", false);
            } else {
                return new Answer("Удалено работников: " + removedCount + "\nЭталонный работник не был добавлен в коллекцию", true);
            }

        } catch (Ask.AskBreak e) {
            return new Answer("Отмена создания работника...", false);
        } catch (Exception e) {
            return new Answer("Ошибка при выполнении команды remove_greater: " + e.getMessage(), false);
        }
    }
}