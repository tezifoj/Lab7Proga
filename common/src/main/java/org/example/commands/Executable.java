package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.network.Answer;

/**
 * Интерфейс, предназначенный для исполнения
 */
public interface Executable {
    Answer execute(String arguments,  Object obj, User u);
}