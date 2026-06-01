package org.example;

import org.example.utility.Console;
import org.example.network.Answer;

public class Exit extends Command {
    private final Console console;

    public Exit(Console console) {
        super("exit", "Завершить программу (без сохранения в файл)");
        this.console = console;
    }

    /**
     * Выполняет команду
     *
     * @return Результат выполнения команды
     */
    @Override
    public Answer execute(String arguments) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }
        return new Answer("Завершение программы...", true);
    }
}
