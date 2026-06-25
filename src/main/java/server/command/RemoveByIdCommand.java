package server.command;

import common.request.Request;
import common.request.RemoveByIdRequest;
import common.response.Response;
import server.collection.CollectionManager;

public class RemoveByIdCommand implements Command {
    private final CollectionManager collectionManager;

    public RemoveByIdCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof RemoveByIdRequest req)) {
            return Response.error("Invalid request type");
        }

        long id = req.getId();
        int userId = request.getUserId();

        if (userId <= 0) {
            return Response.error("User not authenticated");
        }

        boolean removed = collectionManager.removeById(id, userId);

        if (removed) {
            return Response.success("Product with ID " + id + " removed");
        }
        return Response.error("Product with ID " + id + " not found or not yours");
    }

    @Override
    public String getDescription() {
        return "remove product by ID (only yours)";
    }

    @Override
    public String getName() {
        return "remove_by_id";
    }
}