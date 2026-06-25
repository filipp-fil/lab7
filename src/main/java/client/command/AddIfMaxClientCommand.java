package client.command;

import common.model.Product;
import common.request.AddIfMaxRequest;
import common.request.Request;

public class AddIfMaxClientCommand extends BaseClientCommand {
    @Override
    protected Request createRequestWithProduct(Product product) {
        return new AddIfMaxRequest(product);
    }

    @Override
    protected Request createRequestFromString(String productString) {
        return new AddIfMaxRequest(productString);
    }

    @Override
    public String getName() { return "add_if_max"; }

    @Override
    public String getDescription() { return "add if greater than max"; }
}