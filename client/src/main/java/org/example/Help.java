package org.example;

import org.example.network.Answer;
import org.example.network.CommandTypes;

import java.util.Map;

public class Help extends Command {
    private final Map<CommandTypes, String[]> commands;

    public Help(Map<CommandTypes, String[]> commands) {
        super("help", "Вывести справку по доступным командам");
        this.commands = commands;
    }

    @Override
    public Answer execute(String arguments) {
        if (arguments != null && !arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Доступные команды:\n");
        for (var entry : commands.entrySet()) {
            sb.append("  ").append(entry.getValue()[0]).append(" - ").append(entry.getValue()[1]).append("\n");
        }
        return new Answer(sb.toString(), true);
    }
}