package common.registry;

import common.request.Request;
import common.request.CommandType;
import common.response.Response;
import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    private final Map<String, RequestFactory> requestFactories = new HashMap<>();
    private final Map<CommandType, CommandHandler> commandHandlers = new HashMap<>();

    public void register(String commandName, RequestFactory factory, CommandHandler handler, CommandType type) {
        requestFactories.put(commandName.toLowerCase(), factory);
        commandHandlers.put(type, handler);
    }

    public Request parseLine(String line) {
        String[] parts = line.split(" ", 2);
        String name = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";
        RequestFactory factory = requestFactories.get(name);
        if (factory != null) {
            return factory.create(args);
        }
        return null;
    }

    public Response execute(Request request) {
        CommandHandler handler = commandHandlers.get(request.getCommandType());
        if (handler != null) {
            return handler.execute(request);
        }
        return Response.error("Unknown command: " + request.getCommandType());
    }

    public String printHelp() {
        StringBuilder sb = new StringBuilder();
        sb.append("\nAvailable commands:\n");
        for (CommandHandler handler : commandHandlers.values()) {
            sb.append(String.format("  %-40s - %s\n", handler.getName(), handler.getDescription()));
        }
        sb.append(String.format("  %-40s - %s\n", "exit", "exit client"));
        return sb.toString();
    }
}