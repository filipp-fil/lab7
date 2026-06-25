package server.command;

import common.registry.CommandHandler;
import common.request.Request;
import common.response.Response;

public interface Command extends CommandHandler {
    Response execute(Request request);
    String getDescription();
    String getName();
}