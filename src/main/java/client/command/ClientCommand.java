package client.command;

import client.console.ConsoleReader;
import common.request.Request;

public interface ClientCommand {
    Request build(ConsoleReader console, String args);
    String getName();
    String getDescription();
}