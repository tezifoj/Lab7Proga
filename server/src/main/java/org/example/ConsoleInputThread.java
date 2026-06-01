package org.example;

import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

/**
 * Поток для обработки консольного ввода сервера
 */
public class ConsoleInputThread extends Thread {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public ConsoleInputThread(Console console, CollectionWorker collectionWorker) {
        this.console = console;
        this.collectionWorker = collectionWorker;
        setDaemon(true);
        setName("ConsoleInputThread");
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                console.prompt();
                String input = console.readln();
                if (input == null) {
                    break;
                }
                input = input.trim().toLowerCase();
                if (input.isEmpty()) continue;

                if ("save".equals(input)) {
                    Answer result = collectionWorker.saveCollection();
                    if (result.code()) {
                        console.println("$ Коллекция успешно сохранена");
                    } else {
                        console.printError("Ошибка сохранения: " + result.message());
                    }
                } else if ("exit".equals(input)) {
                    console.println("Сохранение коллекции перед выходом...");
                    collectionWorker.saveCollection();
                    console.println("Сервер завершает работу...");
                    System.exit(0);
                } else {
                    console.println("Доступны только команды: save, exit");
                }
            } catch (Exception e) {
                if (!Thread.currentThread().isInterrupted()) {
                    console.printError("Ошибка в серверной консоли: " + e.getMessage());
                }
            }
        }
    }
}