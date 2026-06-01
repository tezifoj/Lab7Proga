package org.example.utility;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Класс для взаимодействия с пользователем через консоль.
 */
public class Console {

    private static final String PROMPT = "$ ";

    private Scanner fileScanner = null;
    private final Scanner consoleScanner = new Scanner(System.in);

    public void print(Object o) {
        System.out.print(o);
    }

    public void println(Object o) {
        System.out.println(o);
    }

    public void printError(Object o) {
        System.err.println("Error: " + o);
    }

    public void printTable(Object o1, Object o2) {
        System.out.printf(" %-35s%-1s%n", o1, o2);
    }

    public boolean canReadln() {
        try {
            return fileScanner != null ? fileScanner.hasNextLine() : true;
        } catch (Exception e) {
            return false;
        }
    }

    public String readln() {
        try {
            if (fileScanner != null) {
                return fileScanner.hasNextLine() ? fileScanner.nextLine() : null;
            }
            return consoleScanner.nextLine();
        } catch (NoSuchElementException | IllegalStateException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Вывод приглашения + принудительный flush
     */
    public void prompt() {
        if (fileScanner == null) {
            System.out.print(PROMPT);
            System.out.flush();
        }
    }

    public String getPrompt() {
        return PROMPT;
    }

    public void selectFileScanner(Scanner scanner) {
        this.fileScanner = scanner;
    }

    public void selectConsoleScanner() {
        this.fileScanner = null;
    }

    public boolean isScriptMode() {
        return fileScanner != null;
    }

    /**
     * Полезный метод для принудительного сброса состояния
     */
    public void reset() {
        selectConsoleScanner();
    }
}