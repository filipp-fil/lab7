package server.command;

import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;

public class InfoCommand implements Command {
    private final CollectionManager collectionManager;

    public InfoCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        String info = String.format("Collection type: ConcurrentSkipListSet\nElements count: %d",
                collectionManager.size());
        return Response.success(info);
    }

    @Override
    public String getDescription() { return "info about collection"; }

    @Override
    public String getName() { return "info"; }
}
