package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.dataBaseUtility.UserService;
import org.example.network.Answer;

import java.util.Arrays;
import java.util.stream.Collectors;

public class UserSetRole extends Command {

    private final UserService userService;

    public UserSetRole(UserService userService) {
        super("user_set_role login:role", "указать пользователю новую роль", "PERMISSION");
        this.userService = userService;
    }

    @Override
    public Answer execute(String arguments, Object obj, User currentUser) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }

        if (currentUser == null) {
            return new Answer("Вы не авторизованы! Пожалуйста, войдите в систему.", false);
        }

        if (!userService.canEval(currentUser, "PERMISSION")) {
            return new Answer("Недостаточно прав! Требуется право PERMISSION.", false);
        }

        try {
            String args = arguments.trim();

            if (args.equals(":")) {
                return new Answer(stats(), true);
            }

            // Разбор аргументов: login:role
            String[] parts = args.split(":", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат! Ожидается: login:role\n\n" + stats(), false);
            }

            String login = parts[0].trim();
            String role = parts[1].trim();

            if (login.isEmpty() || role.isEmpty()) {
                return new Answer("Логин и роль не могут быть пустыми!\n\n" + stats(), false);
            }

            User targetUser = userService.getUser(login);
            if (targetUser == null) {
                return new Answer("Пользователь '" + login + "' не найден!\n\n" + stats(), false);
            }

            boolean set = userService.setRole(targetUser, role);

            if (set) {
                return new Answer("OK\n\n" + stats(), true);
            } else {
                return new Answer("NOOK: Ошибка при назначении роли\n\n" + stats(), false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка: " + e.getMessage() + "\n\n" + stats(), false);
        }
    }

    private String stats() {
        return "users:\n " + Arrays.stream(userService.getUsers())
                .map(user -> user.getLogin() + ":" + user.getRole())
                .distinct()
                .collect(Collectors.joining("\n "));
    }
}