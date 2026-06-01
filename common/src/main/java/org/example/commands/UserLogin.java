package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.dataBaseUtility.UserService;
import org.example.network.Answer;

public class UserLogin extends Command {
    private final UserService userService;

    public UserLogin(UserService userService) {
        super("login", "авторизация пользователя", "DEFAULT");
        this.userService = userService;
    }

    @Override
    public Answer execute(String arguments, Object obj, User currentUser) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: 'login login:password'", false);
        }

        try {
            String[] parts = arguments.trim().split(":", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат! Ожидается: login:password", false);
            }

            String login = parts[0].trim();
            String password = parts[1].trim();

            if (login.isEmpty() || password.isEmpty()) {
                return new Answer("Логин и пароль не могут быть пустыми!", false);
            }

            boolean success = userService.loginUser(login, password);
            if (success) {
                return new Answer("OK: Добро пожаловать, " + login + "!", true);
            } else {
                return new Answer("NOOK: Неверный логин или пароль", false);
            }
        } catch (Exception e) {
            return new Answer("Ошибка авторизации: " + e.getMessage(), false);
        }
    }
}