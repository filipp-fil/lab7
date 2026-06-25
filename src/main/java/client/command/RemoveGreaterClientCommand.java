package client.command;

import common.model.Product;
import common.request.RemoveGreaterRequest;
import common.request.Request;

public class RemoveGreaterClientCommand extends BaseClientCommand {
    @Override
    protected Request createRequestWithProduct(Product product) {
        return new RemoveGreaterRequest(product);
    }

    @Override
    protected Request createRequestFromString(String productString) {
        return new RemoveGreaterRequest(productString);
    }

    @Override
    public String getName() { return "remove_greater"; }

    @Override
    public String getDescription() { return "remove all greater than given"; }
}