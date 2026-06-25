package client.command;

import common.model.Product;
import common.request.AddRequest;
import common.request.Request;

public class AddClientCommand extends BaseClientCommand {
    @Override
    protected Request createRequestWithProduct(Product product) {
        return new AddRequest(product);
    }

    @Override
    protected Request createRequestFromString(String productString) {
        return new AddRequest(productString);
    }

    @Override
    public String getName() { return "add"; }

    @Override
    public String getDescription() { return "add product"; }
}