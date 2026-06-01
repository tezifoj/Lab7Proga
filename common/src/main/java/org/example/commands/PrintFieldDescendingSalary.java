package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

public class PrintFieldDescendingSalary extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public PrintFieldDescendingSalary(Console console, CollectionWorker collectionWorker) {
        super("print_field_descending_salary", "Вывести значение поля salary всех элементов в порядке убывания", "SHOW");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        try {
            if (arguments != null && !arguments.isEmpty()) {
                return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
            }

            Vector<Worker> collection = collectionWorker.getCollectionAsVector();
            if (collection.isEmpty()) {
                return new Answer("Коллекция пуста!", false);
            }

            List<Double> salaries = new ArrayList<>();

            for (Worker worker : collection) {
                Double salary = worker.getSalary();
                if (salary != null) {
                    salaries.add(salary);
                }
            }

            salaries.sort(Comparator.reverseOrder());

            StringBuilder result = new StringBuilder();
            result.append("Значения поля salary всех элементов в порядке убывания:\n");

            if (salaries.isEmpty()) {
                result.append("Нет элементов с указанным значением salary (все salary = null)");
            } else {
                for (int i = 0; i < salaries.size(); i++) {
                    result.append(i + 1).append(". ").append(salaries.get(i)).append("\n");
                }
            }

            return new Answer(result.toString(), true);

        } catch (Exception e) {
            return new Answer("Ошибка при выполнении команды print_field_descending_salary: " + e.getMessage(), false);
        }
    }
}