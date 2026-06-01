package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.dataBaseUtility.UserService;
import org.example.network.Answer;
import org.example.workers.CommandWorker;

import java.util.Arrays;
import java.util.stream.Collectors;

public class UserAddFunctionality extends Command {
    private final UserService userService;
    private final CommandWorker commandWorker;

    public UserAddFunctionality(UserService userService, CommandWorker commandWorker) {
        super("user_add_functionality role:func", " добавляет функциональность у роли", "PERMISSION");
        this.userService = userService;
        this.commandWorker = commandWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        if (user == null) {
            return new Answer("Вы не авторизованы! Пожалуйста, войдите в систему.", false);
        }

        if (!userService.canEval(user, "PERMISSION")) {
            return new Answer("Недостаточно прав! Требуется право PERMISSION.", false);
        }

        try {
            String args = arguments.trim();

            if (args.equals(":")) {
                return new Answer(stats(), true);
            }

            String[] parts = args.split(":", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат! Ожидается: role:func\n\n" + stats(), false);
            }

            String role = parts[0].trim();
            String func = parts[1].trim();

            if (role.isEmpty() || func.isEmpty()) {
                return new Answer("Роль и функция не могут быть пустыми!\n\n" + stats(), false);
            }

            boolean added = userService.addFunctionality(role, func);

            if (added) {
                return new Answer("OK\n\n" + stats(), true);
            } else {
                return new Answer("NOOK: Не удалось добавить функциональность\n\n" + stats(), false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка: " + e.getMessage() + "\n\n" + stats(), false);
        }
    }

    private String stats() {
        String functionalities = commandWorker.getCommands().values().stream()
                .filter(command -> !command.getFunctionality().equals("DEFAULT"))
                .map(Command::getFunctionality)
                .distinct()
                .collect(Collectors.joining(",")) + ",REMOVEALL";

        String roleStats = Arrays.stream(userService.getUsers())
                .map(User::getRole)
                .distinct()
                .map(role -> role + ":" + userService.getFunctionality(role))
                .collect(Collectors.joining("\n "));

        return "functionality: " + functionalities + "\nrole:functionality:\n " + roleStats;
    }
}
