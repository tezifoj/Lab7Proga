package org.example.commands;

import org.example.dataBaseUtility.User;
import org.example.models.Organization;
import org.example.models.Worker;
import org.example.network.Answer;
import org.example.utility.Console;
import org.example.workers.CollectionWorker;

import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class GroupCountingByOrganization extends Command {
    private final Console console;
    private final CollectionWorker collectionWorker;

    public GroupCountingByOrganization(Console console, CollectionWorker collectionWorker) {
        super("group_counting_by_organization", "Сгруппировать элементы коллекции по значению поля organization, вывести количество элементов в каждой группе", "SHOW");
        this.console = console;
        this.collectionWorker = collectionWorker;
    }

    @Override
    public Answer execute(String arguments, Object obj, User user) {
        try {
            if (arguments != null && !arguments.isEmpty()) {
                return new Answer("Неправильное количество аргументов!\nИспользование: '" + getName() + "'", false);
            }

            Vector<Worker> collection = collectionWorker.getCollectionAsVector();
            if (collection.isEmpty()) {
                return new Answer("Коллекция пуста! Нечего группировать.", false);
            }

            Map<Organization, Integer> organizationGroups = new HashMap<>();

            for (Worker worker : collection) {
                Organization org = worker.getOrganization();
                organizationGroups.put(org, organizationGroups.getOrDefault(org, 0) + 1);
            }

            StringBuilder result = new StringBuilder();
            result.append("Результаты группировки по организациям:\n\n");

            int groupNumber = 1;
            for (Map.Entry<Organization, Integer> entry : organizationGroups.entrySet()) {
                Organization org = entry.getKey();
                Integer count = entry.getValue();

                result.append("Группа #").append(groupNumber++).append(":\n");

                if (org == null) {
                    result.append("Организация: null (работники без организации)\n");
                } else {
                    result.append("Организация:\n");
                    result.append("  Количество сотрудников: ").append(org.getEmployeesCount()).append("\n");
                    result.append("  Тип организации: ").append(org.getType()).append("\n");
                    result.append("  Адрес: ").append(org.getOfficialAddress()).append("\n");
                }
                result.append("Количество работников в группе: ").append(count).append("\n\n");
            }

            return new Answer(result.toString(), true);

        } catch (Exception e) {
            return new Answer("Ошибка при выполнении команды group_counting_by_organization: " + e.getMessage(), false);
        }
    }
}