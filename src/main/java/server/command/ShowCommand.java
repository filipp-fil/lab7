package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ShowCommand implements Command {
    private final CollectionManager collectionManager;

    public ShowCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            var collection = collectionManager.getCollection();
            if (collection == null) {
                return Response.success("Collection is empty");
            }

            List<Product> products = collection.stream()
                    .sorted(Comparator.comparingLong(Product::getId))
                    .collect(Collectors.toList());

            if (products.isEmpty()) {
                return Response.success("Collection is empty");
            }
            return Response.withProducts(products);
        } catch (Exception e) {
            e.printStackTrace();
            return Response.error("Error showing products: " + e.getMessage());
        }
    }

    @Override
    public String getDescription() {
        return "show all products";
    }

    @Override
    public String getName() {
        return "show";
    }
}