package server.command;

import common.registry.CommandRegistry;
import common.request.Request;
import common.response.Response;

public class HelpCommand implements Command {
    private final CommandRegistry registry;

    public HelpCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Response execute(Request request) {
        return Response.success(registry.printHelp());
    }

    @Override
    public String getDescription() { return "show this help"; }

    @Override
    public String getName() { return "help"; }
}
