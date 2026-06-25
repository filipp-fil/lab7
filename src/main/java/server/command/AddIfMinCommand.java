package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddIfMinCommand implements Command {
    private final CollectionManager collectionManager;

    public AddIfMinCommand(CollectionManager collectionManager) {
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

            if (collectionManager.addIfMin(product, userId)) {
                return Response.success("Added (less than min)");
            }
            return Response.success("Not added (not less than min)");
        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "add if less than min"; }

    @Override
    public String getName() { return "add_if_min"; }
}