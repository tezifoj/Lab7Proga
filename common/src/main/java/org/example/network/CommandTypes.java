package org.example.network;

import java.io.Serializable;

public enum CommandTypes implements Serializable {
    Add("add"),
    Clear("clear"),
    ExecuteScript("execute_script"),
    Exit("exit"),
    Help("help"),
    History("history"),
    Info("info"),
    RemoveById("remove_by_id"),
    RemoveGreater("remove_greater"),
    Show("show"),
    Update("update"),
    AddIfMin("add_if_min"),
    Shuffle("shuffle"),
    GroupCountingByOrganization("group_counting_by_organization"),
    FilterGreaterThanStatus("filter_greater_than_status"),
    PrintFieldDescendingSalary("print_field_descending_salary"),
    UserAddFunctionality("user_add_functionality"),
    UserCreate("create_user"),
    UserRemoveFunctionality("user_remove_functionality"),
    Login("login"),
    UserSetRole("user_set_role");

    private final String commandName;

    CommandTypes(String commandName) {
        this.commandName = commandName;
    }

    public String getCommandName() {
        return commandName;
    }

    public static CommandTypes getByString(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }

        String lowerMessage = message.toLowerCase().trim();

        for (CommandTypes cmd : values()) {
            if (cmd.commandName.equals(lowerMessage)) {
                return cmd;
            }
        }
        return null;
    }
}