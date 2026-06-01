package org.example.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;
import org.example.workers.WorkerValidator;

import java.util.Date;

public class Update extends Command {

    private final Console console;
    private final CollectionWorker collectionWorker;
    private final WorkerValidator validator = new WorkerValidator();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    public Update(Console console, CollectionWorker collectionWorker) {
        super("update <ID> {element}", "Обновить значение элемента коллекции по ID", "UPDATE");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Не переданы данные для обновления", false);
        }
        if (user == null) {
            return new Answer("Вы не авторизованы!", false);
        }

        try {
            String[] parts = arguments.trim().split("\\s+", 2);
            if (parts.length < 2) {
                return new Answer("Неверный формат. Ожидается: id {json}", false);
            }

            long id = Long.parseLong(parts[0].trim());
            String json = parts[1];

            Worker newWorker = mapper.readValue(json, Worker.class);
            newWorker.setId(id);

            WorkerValidator.ValidationResult validationResult = validator.validateWorker(newWorker, 0);

            if (!validationResult.isValid()) {
                return new Answer("Поля работника не валидны!\n" +
                        String.join("\n", validationResult.getErrors()), false);
            }

            Worker oldWorker = collectionWorker.byId(id);
            if (oldWorker == null) {
                return new Answer("Элемент с ID " + id + " не найден", false);
            }

            if (newWorker.getCreationDate() == null) {
                newWorker.setCreationDate(oldWorker.getCreationDate());
            }

            boolean updated = collectionWorker.update(newWorker, user);
            if (updated) {
                return new Answer("Работник с ID " + id + " успешно обновлён!", true);
            } else {
                return new Answer("Недостаточно прав или не удалось обновить работника", false);
            }

        } catch (NumberFormatException e) {
            return new Answer("Неверный формат ID", false);
        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка при обновлении: " + e.getMessage(), false);
        }
    }
}