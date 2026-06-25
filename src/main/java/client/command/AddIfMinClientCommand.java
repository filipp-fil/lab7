package client.command;

import common.model.Product;
import common.request.AddIfMinRequest;
import common.request.Request;

public class AddIfMinClientCommand extends BaseClientCommand {
    @Override
    protected Request createRequestWithProduct(Product product) {
        return new AddIfMinRequest(product);
    }

    @Override
    protected Request createRequestFromString(String productString) {
        return new AddIfMinRequest(productString);
    }

    @Override
    public String getName() { return "add_if_min"; }

    @Override
    public String getDescription() { return "add if less than min"; }
}