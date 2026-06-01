package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.workers.CollectionWorker;

/**
 * Команда 'clear'. Очищает коллекцию.
 */
public class Clear extends Command {
    private final CollectionWorker collectionWorker;

    public Clear(CollectionWorker collectionWorker) {
        super("clear", "очистить коллекцию", "REMOVE");
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }
        if (user == null) {
            return new Answer("Вы не авторизованы!", false);
        }

        for (var worker : collectionWorker.getCollection().toArray()) {
            collectionWorker.remove(((Worker) worker).getId(), user);
        }

        collectionWorker.update();
        return new Answer("Коллекция очищена!", true);
    }
}