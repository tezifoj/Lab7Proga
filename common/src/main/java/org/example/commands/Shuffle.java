package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

import java.util.Collections;
import java.util.Vector;

public class Shuffle extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public Shuffle(Console console, CollectionWorker collectionWorker) {
        super("shuffle", "Перемешать элементы коллекции в случайном порядке", "UPDATE");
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
                return new Answer("Коллекция пуста! Нечего перемешивать.", false);
            }

            int oldSize = collection.size();
            Collections.shuffle(collection);

            if (collection.size() == oldSize) {
                return new Answer("Коллекция успешно перемешана!\nТекущий размер коллекции: " + collection.size(), true);
            } else {
                return new Answer("Ошибка: размер коллекции изменился после перемешивания!", false);
            }

        } catch (Exception e) {
            return new Answer("Ошибка при выполнении команды shuffle: " + e.getMessage(), false);
        }
    }
}