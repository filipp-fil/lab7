package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddCommand implements Command {
    private final CollectionManager collectionManager;

    public AddCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product product = ProductFactory.createProduct(request);
            int userId = request.getUserId();

            if (userId <= 0) {
                return Response.error("User not authenticated");
            }

            boolean success = collectionManager.add(product, userId);

            if (success) {
                return Response.success("Product added! ID: " + product.getId());
            } else {
                return Response.error("Failed to add product");
            }
        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Response.error("Error: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "add new product";
    }

    @Override
    public String getName() {
        return "add";
    }
}