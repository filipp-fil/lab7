package client;

import client.command.*;
import client.console.ConsoleReader;
import common.request.*;
import java.util.HashMap;
import java.util.Map;

public class ClientCommandRegistry {
    private final Map<String, ClientCommand> commands = new HashMap<>();

    public ClientCommandRegistry() {
        registerCommands();
    }

    private void registerCommands() {
        register(new SimpleClientCommand("help", "show help", HelpRequest::new));
        register(new SimpleClientCommand("info", "info about collection", InfoRequest::new));
        register(new SimpleClientCommand("show", "show all products", ShowRequest::new));
        register(new SimpleClientCommand("clear", "clear collection", ClearRequest::new));
        register(new SimpleClientCommand("print_descending", "print in descending order", PrintDescendingRequest::new));
        register(new SimpleClientCommand("print_unique_manufacture_cost", "print unique costs", PrintUniqueCostRequest::new));
        register(new AddClientCommand());
        register(new UpdateClientCommand());
        register(new RemoveByIdClientCommand());
        register(new AddIfMaxClientCommand());
        register(new AddIfMinClientCommand());
        register(new RemoveGreaterClientCommand());
        register(new FilterByManufacturerClientCommand());
        register(new ExecuteScriptClientCommand());
    }

    private void register(ClientCommand command) {
        commands.put(command.getName(), command);
    }

    public ClientCommand get(String name) {
        return commands.get(name.toLowerCase());
    }

    public Request buildRequest(String cmd, String args, ConsoleReader console) {
        ClientCommand command = get(cmd);
        if (command != null) {
            return command.build(console, args);
        }
        return null;
    }
}