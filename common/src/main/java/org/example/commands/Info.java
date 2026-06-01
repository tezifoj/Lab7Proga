package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

import java.time.LocalDateTime;

public class Info extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public Info(Console console, CollectionWorker collectionWorker) {
        super("info", "Вывести информацию о коллекции", "DEFAULT");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        LocalDateTime lastInitTime = collectionWorker.getLastInitTime();
        String lastInitTimeString = (lastInitTime == null) ? "в данной сессии инициализации еще не происходило" :
                lastInitTime.toLocalDate().toString() + " " + lastInitTime.toLocalTime().toString();

        LocalDateTime lastSaveTime = collectionWorker.getLastSaveTime();
        String lastSaveTimeString = (lastSaveTime == null) ? "в данной сессии сохранения еще не происходило" :
                lastSaveTime.toLocalDate().toString() + " " + lastSaveTime.toLocalTime().toString();

        StringBuilder result = new StringBuilder();
        result.append("Сведения о коллекции:\n");
        result.append(" Тип: ").append(collectionWorker.getCollection().getClass()).append("\n");
        result.append(" Количество элементов: ").append(collectionWorker.getCollection().size()).append("\n");
        result.append(" Дата последнего сохранения: ").append(lastSaveTimeString).append("\n");
        result.append(" Дата последней инициализации: ").append(lastInitTimeString);

        return new Answer(result.toString(), true);
    }
}