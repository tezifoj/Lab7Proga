package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

public class Show extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public Show(Console console, CollectionWorker collectionWorker) {
        super("show", "Вывести все элементы коллекции", "SHOW");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        return new Answer(collectionWorker.toString(), true);
    }
}