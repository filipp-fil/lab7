package client.command;

import client.console.ConsoleReader;
import common.request.Request;
import java.util.function.Supplier;

public class SimpleClientCommand implements ClientCommand {
    private final String name;
    private final String description;
    private final Supplier<Request> requestSupplier;

    public SimpleClientCommand(String name, String description, Supplier<Request> requestSupplier) {
        this.name = name;
        this.description = description;
        this.requestSupplier = requestSupplier;
    }

    @Override
    public Request build(ConsoleReader console, String args) {
        return requestSupplier.get();
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getDescription() { return description; }
}