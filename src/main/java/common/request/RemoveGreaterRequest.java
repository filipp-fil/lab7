package common.request;

import common.model.Product;

public class RemoveGreaterRequest extends BaseRequest implements ProductHolder {
    private static final long serialVersionUID = 1L;
    private final Product product;
    private final String productString;

    public RemoveGreaterRequest(Product product) {
        this.product = product;
        this.productString = null;
    }

    public RemoveGreaterRequest(String productString) {
        this.product = null;
        this.productString = productString;
    }

    public Product getProduct() { return product; }
    public String getProductString() { return productString; }

    @Override
    public CommandType getCommandType() { return CommandType.REMOVE_GREATER; }
}