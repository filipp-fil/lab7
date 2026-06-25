package common.request;

import common.model.Product;

public class UpdateRequest extends BaseRequest implements ProductHolder {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final Product product;
    private final String productString;

    public UpdateRequest(long id, Product product) {
        this.id = id;
        this.product = product;
        this.productString = null;
    }

    public UpdateRequest(long id, String productString) {
        this.id = id;
        this.product = null;
        this.productString = productString;
    }

    public long getId() { return id; }
    public Product getProduct() { return product; }
    public String getProductString() { return productString; }

    @Override
    public CommandType getCommandType() { return CommandType.UPDATE; }
}