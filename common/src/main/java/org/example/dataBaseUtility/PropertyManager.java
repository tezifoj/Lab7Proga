package org.example.dataBaseUtility;

import org.example.utility.Console;

import java.io.*;
import java.util.Properties;

public class PropertyManager {
    private final String fileName;
    private final Console console;
    private Properties properties = new Properties();

    public PropertyManager(String fileName, Console console) {
        this.fileName = fileName;
        this.console = console;
    }

    public boolean readConf() {
        try {
            File file = new File(fileName);
            if (!file.exists()) {
                console.printError("Файл конфигурации '" + fileName + "' не найден!");
                return false;
            }

            try (FileInputStream fis = new FileInputStream(file)) {
                properties.load(fis);
                console.println("Конфигурация успешно загружена: " + fileName);

                // Для отладки - вывести все ключи
                console.println("Загруженные настройки:");
                for (String key : properties.stringPropertyNames()) {
                    console.println("  " + key + " = " + properties.getProperty(key));
                }
                return true;
            }
        } catch (IOException e) {
            console.printError("Ошибка чтения конфигурации: " + e.getMessage());
            return false;
        }
    }

    public String getProperty(String key, String defaultValue) {
        String value = properties.getProperty(key, defaultValue);
        if (value == null || value.isEmpty()) {
            console.printError("Настройка '" + key + "' не найдена, используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
        return value;
    }

    public int getProperty(String key, int defaultValue) {
        try {
            String value = properties.getProperty(key);
            if (value == null || value.isEmpty()) {
                console.printError("Настройка '" + key + "' не найдена, используется значение по умолчанию: " + defaultValue);
                return defaultValue;
            }
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            console.printError("Неверный формат настройки '" + key + "', используется значение по умолчанию: " + defaultValue);
            return defaultValue;
        }
    }
}