package server.command;

import common.request.Request;
import common.request.FilterByManufacturerRequest;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;
import java.util.List;

public class FilterByManufacturerCommand implements Command {
    private final CollectionManager collectionManager;

    public FilterByManufacturerCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof FilterByManufacturerRequest req)) {
            return Response.error("Invalid request type");
        }
        String name = req.getName();
        List<Product> products = collectionManager.filterByManufacturer(name);
        if (products.isEmpty()) {
            return Response.success("Products not found");
        }
        return Response.withProducts(products);
    }

    @Override
    public String getDescription() { return "filter by manufacturer"; }

    @Override
    public String getName() { return "filter_by_manufacturer"; }
}