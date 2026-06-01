package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.network.Answer;

public class Exit extends Command {

    public Exit() {
        super("exit", "Завершить программу (без сохранения в файл)", "EXIT");
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        if (user == null) {
            return new Answer("Вы не авторизованы!", false);
        }

        return new Answer("Сервер завершает работу...", true);
    }
}