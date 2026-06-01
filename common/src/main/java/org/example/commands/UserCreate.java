package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.dataBaseUtility.UserService;
import org.example.network.Answer;

public class UserCreate extends Command {
    private final UserService userService;

    public UserCreate(UserService userService) {
        super("create_user login:password", "создать нового пользователя", "DEFAULT");
        this.userService = userService;
    }

    @Override
    public Answer execute(String arguments, Object obj, User currentUser) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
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

            boolean added = userService.addUser(login, password);

            if (added) {
                return new Answer("OK", true);
            } else {
                return new Answer("NOOK: Пользователь с таким логином уже существует", false);
            }

        } catch (ArrayIndexOutOfBoundsException e) {
            return new Answer("Неверный формат! Ожидается: login:password", false);
        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка при создании пользователя: " + e.getMessage(), false);
        }
    }
}