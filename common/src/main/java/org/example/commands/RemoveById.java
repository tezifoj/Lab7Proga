package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

public class RemoveById extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public RemoveById(Console console, CollectionWorker collectionWorker) {
        super("remove_by_id <ID>", "Удалить элемент из коллекции по ID", "REMOVE");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments == null || arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }
        if (user == null) {
            return new Answer("Вы не авторизованы!", false);
        }

        long id;
        try {
            id = Long.parseLong(arguments.trim());
        } catch (NumberFormatException e) {
            return new Answer("ID не распознан", false);
        }

        Worker worker = collectionWorker.byId(id);
        if (worker == null) {
            return new Answer("Работник с ID " + id + " не найден", false);
        }

        boolean removed = collectionWorker.remove(id, user);
        if (removed) {
            return new Answer("Работник с ID " + id + " успешно удалён!", true);
        } else {
            return new Answer("Недостаточно прав: нельзя удалить чужого работника", false);
        }
    }
}