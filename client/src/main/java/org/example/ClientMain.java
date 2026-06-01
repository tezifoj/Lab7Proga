package org.example;

import org.example.utility.Console;

public class ClientMain {
    public static void main(String[] args) {
        Console console = new Console();

        try {
            Client client = new Client(console);
            client.interactiveMode();
        } catch (Exception e) {
            console.printError("Ошибка в клиенте: " + e.getMessage());
            e.printStackTrace();
        }
    }
}