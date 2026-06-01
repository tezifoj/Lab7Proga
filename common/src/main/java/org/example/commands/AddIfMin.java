package org.example.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.dataBaseUtility.User;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;
import org.example.workers.WorkerValidator;

import java.util.Date;

public class AddIfMin extends Command {

    private final Console console;
    private final CollectionWorker collectionWorker;
    private final WorkerValidator validator = new WorkerValidator();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public AddIfMin(Console console, CollectionWorker collectionWorker) {
        super("add_if_min {element}", "Добавить новый элемент, если его salary меньше минимального", "ADD");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        if (arguments == null || arguments.trim().isEmpty()) {
            return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
        }
        if (user == null) {
            return new Answer("Вы не авторизованы! Пожалуйста, войдите в систему.", false);
        }

        try {
            Worker worker = mapper.readValue(arguments, Worker.class);

            WorkerValidator.ValidationResult validationResult = validator.validateWorker(worker, 0);

            if (!validationResult.isValid()) {
                return new Answer("Поля работника не валидны!\n" +
                        String.join("\n", validationResult.getErrors()), false);
            }

            var collection = collectionWorker.getCollection();

            Double minSalary = collection.stream()
                    .map(Worker::getSalary)
                    .filter(s -> s != null)
                    .min(Double::compareTo)
                    .orElse(null);

            if (minSalary != null && worker.getSalary() != null && worker.getSalary() >= minSalary) {
                return new Answer("Работник не добавлен: salary не меньше минимального (" + minSalary + ")", false);
            }

            if (worker.getCreationDate() == null) {
                worker.setCreationDate(new Date());
            }

            boolean added = collectionWorker.add(worker, user);

            if (added) {
                return new Answer("Работник успешно добавлен! ID = " + worker.getId(), true);
            } else {
                return new Answer("Ошибка при добавлении работника в базу данных", false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return new Answer("Ошибка: " + e.getMessage(), false);
        }
    }
}