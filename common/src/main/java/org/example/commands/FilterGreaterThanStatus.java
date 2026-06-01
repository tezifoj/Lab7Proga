package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Status;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

import java.util.Vector;

public class FilterGreaterThanStatus extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public FilterGreaterThanStatus(Console console, CollectionWorker collectionWorker) {
        super("filter_greater_than_status status", "Вывести элементы, значение поля status которого больше заданного", "SHOW");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        try {
            if (arguments == null || arguments.isEmpty()) {
                return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
            }

            String statusArg = arguments.trim();
            Status filterStatus;

            try {
                filterStatus = Status.valueOf(statusArg.toUpperCase());
            } catch (IllegalArgumentException e) {
                return new Answer("Статус '" + statusArg + "' не существует!\nДоступные статусы: " + Status.names(), false);
            }

            Vector<Worker> collection = collectionWorker.getCollectionAsVector();
            if (collection.isEmpty()) {
                return new Answer("Коллекция пуста!", false);
            }

            Vector<Worker> filteredWorkers = new Vector<>();
            for (Worker worker : collection) {
                Status workerStatus = worker.getStatus();
                if (workerStatus != null && workerStatus.compareTo(filterStatus) > 0) {
                    filteredWorkers.add(worker);
                }
            }

            if (filteredWorkers.isEmpty()) {
                return new Answer("Работники со статусом больше '" + filterStatus + "' не найдены.", false);
            }

            StringBuilder result = new StringBuilder();
            result.append("Найдено работников со статусом больше '").append(filterStatus).append("': ").append(filteredWorkers.size()).append("\n\n");

            for (int i = 0; i < filteredWorkers.size(); i++) {
                Worker worker = filteredWorkers.get(i);
                result.append("Работник #").append(i + 1).append(":\n");
                result.append("ID: ").append(worker.getId()).append("\n");
                result.append("Имя: ").append(worker.getName()).append("\n");
                result.append("Статус: ").append(worker.getStatus()).append("\n");
                result.append("Зарплата: ").append(worker.getSalary() != null ? worker.getSalary() : "не указана").append("\n");
                result.append("Координаты: (").append(worker.getCoordinates().getX()).append(", ").append(worker.getCoordinates().getY()).append(")\n");

                if (worker.getOrganization() != null) {
                    result.append("Организация: ").append(worker.getOrganization().getType())
                            .append(" (сотрудников: ").append(worker.getOrganization().getEmployeesCount()).append(")\n");
                } else {
                    result.append("Организация: не указана\n");
                }

                result.append("Дата создания: ").append(worker.getCreationDate()).append("\n");
                result.append("Дата начала: ").append(worker.getStartDate()).append("\n");
                result.append("Дата окончания: ").append(worker.getEndDate() != null ? worker.getEndDate() : "не указана").append("\n");
                result.append("\n");
            }

            return new Answer(result.toString(), true);

        } catch (Exception e) {
            return new Answer("Ошибка при выполнении команды filter_greater_than_status: " + e.getMessage(), false);
        }
    }
}