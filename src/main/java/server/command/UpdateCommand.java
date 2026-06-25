package server.command;

import common.request.Request;
import common.request.UpdateRequest;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;
import java.util.Optional;

public class UpdateCommand implements Command {
    private final CollectionManager collectionManager;

    public UpdateCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof UpdateRequest req)) {
            return Response.error("Invalid request type");
        }

        long id = req.getId();
        Optional<Product> oldProductOpt = collectionManager.findById(id);

        if (oldProductOpt.isEmpty()) {
            return Response.error("Product with ID " + id + " not found");
        }

        try {
            Product newProductData = ProductFactory.createProduct(request);
            int userId = request.getUserId();

            if (userId <= 0) {
                return Response.error("User not authenticated");
            }

            boolean updated = collectionManager.updateProduct(id, newProductData, userId);

            if (updated) {
                return Response.success("Product with ID " + id + " updated");
            } else {
                return Response.error("Product not yours or not found");
            }
        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "update product by ID (only yours)";
    }

    @Override
    public String getName() {
        return "update";
    }
}