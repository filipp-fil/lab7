package server.factory;

import common.model.Product;
import common.request.ProductHolder;
import common.request.Request;
import server.parser.ProductParser;

public class ProductFactory {
    public static Product createProduct(Request request) throws ProductCreationException {
        if (request instanceof ProductHolder holder) {
            String productString = holder.getProductString();
            Product product = holder.getProduct();
            if (productString != null && !productString.isEmpty()) {
                try {
                    return ProductParser.parseFromString(productString);
                } catch (ProductParser.ParseException e) {
                    throw new ProductCreationException("Parse error: " + e.getMessage());
                }
            } else if (product != null) {
                return product;
            }
        }
        throw new ProductCreationException("Request does not contain product: " + request.getClass().getSimpleName());
    }

    public static class ProductCreationException extends Exception {
        public ProductCreationException(String message) {
            super(message);
        }
    }
}