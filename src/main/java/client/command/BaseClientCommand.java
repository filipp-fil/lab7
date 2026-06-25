package client.command;

import client.console.ConsoleReader;
import common.model.Product;
import common.request.Request;

public abstract class BaseClientCommand implements ClientCommand {
    protected abstract Request createRequestWithProduct(Product product);
    protected abstract Request createRequestFromString(String productString);

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args != null && args.startsWith("{")) {
            return createRequestFromString(args);
        } else {
            return createRequestWithProduct(console.readProduct());
        }
    }
}