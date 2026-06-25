package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddIfMaxCommand implements Command {
    private final CollectionManager collectionManager;

    public AddIfMaxCommand(CollectionManager collectionManager) {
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

            if (collectionManager.addIfMax(product, userId)) {
                return Response.success("Added (greater than max)");
            }
            return Response.success("Not added (not greater than max)");
        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "add if greater than max"; }

    @Override
    public String getName() { return "add_if_max"; }
}