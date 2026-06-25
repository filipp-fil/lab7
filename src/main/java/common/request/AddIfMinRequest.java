package common.request;

import common.model.Product;

public class AddIfMinRequest extends BaseRequest implements ProductHolder {
    private static final long serialVersionUID = 1L;
    private final Product product;
    private final String productString;

    public AddIfMinRequest(Product product) {
        this.product = product;
        this.productString = null;
    }

    public AddIfMinRequest(String productString) {
        this.product = null;
        this.productString = productString;
    }

    public Product getProduct() { return product; }
    public String getProductString() { return productString; }

    @Override
    public CommandType getCommandType() { return CommandType.ADD_IF_MIN; }
}