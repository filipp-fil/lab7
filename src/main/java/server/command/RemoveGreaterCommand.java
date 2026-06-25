package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

public class RemoveGreaterCommand implements Command {
    private final CollectionManager collectionManager;

    public RemoveGreaterCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product threshold = ProductFactory.createProduct(request);
            int userId = request.getUserId();

            if (userId <= 0) {
                return Response.error("User not authenticated");
            }

            int removed = collectionManager.removeGreater(threshold, userId);
            return Response.success("Removed elements: " + removed);
        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "remove all elements greater than given (only yours)"; }

    @Override
    public String getName() { return "remove_greater"; }
}