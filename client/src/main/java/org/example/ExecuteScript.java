package org.example;

import org.example.network.Answer;
import org.example.utility.Console;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ExecuteScript extends Command {
    private final Console console;

    public ExecuteScript(Console console) {
        super("execute_script", "Исполнить скрипт из указанного файла");
        this.console = console;
    }

    @Override
    public Answer execute(String arguments) {
        if (arguments == null || arguments.isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: 'execute_script <file_name>'", false);
        }

        String fileName = arguments.trim();
        File scriptFile = new File(fileName);

        if (!scriptFile.exists()) {
            return new Answer("Файл '" + fileName + "' не существует!", false);
        }

        if (!scriptFile.canRead()) {
            return new Answer("Нет прав на чтение файла '" + fileName + "'!", false);
        }

        try (Scanner fileScanner = new Scanner(scriptFile)) {
            return new Answer("Начинаю выполнение скрипта '" + fileName + "'...", true);
        } catch (FileNotFoundException e) {
            return new Answer("Файл '" + fileName + "' не найден!", false);
        }
    }
}