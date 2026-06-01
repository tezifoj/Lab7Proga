package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

public class Save extends Command {

    private final Console console;
    private final CollectionWorker collectionWorker;

    public Save(Console console, CollectionWorker collectionWorker) {
        super("save", "Сохранить коллекцию в файл", "SAVE");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments != null && !arguments.trim().isEmpty()) {
            return new Answer("Команда save не принимает аргументов", false);
        }

        if (user == null) {
            return new Answer("Вы не авторизованы!", false);
        }

        Answer result = collectionWorker.saveCollection();

        if (result.code()) {
            console.println("Коллекция успешно сохранена в файл.");
            return new Answer("Коллекция сохранена!", true);
        } else {
            console.printError("Ошибка сохранения коллекции: " + result.message());
            return new Answer("Ошибка сохранения: " + result.message(), false);
        }
    }
}