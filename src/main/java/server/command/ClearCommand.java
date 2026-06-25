package server.command;

import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;

public class ClearCommand implements Command {
    private final CollectionManager collectionManager;

    public ClearCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        int userId = request.getUserId();

        if (userId <= 0) {
            return Response.error("User not authenticated");
        }

        collectionManager.clear(userId);
        return Response.success("Your products removed from collection");
    }

    @Override
    public String getDescription() { return "clear collection (only your products)"; }

    @Override
    public String getName() { return "clear"; }
}