package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class PrintDescendingCommand implements Command {
    private final CollectionManager collectionManager;

    public PrintDescendingCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        List<Product> products = collectionManager.getCollection().stream()
                .sorted(Comparator.comparingLong(Product::getId).reversed())
                .collect(Collectors.toList());
        if (products.isEmpty()) {
            return Response.success("Collection is empty");
        }
        return Response.withProducts(products);
    }

    @Override
    public String getDescription() { return "print in descending order"; }

    @Override
    public String getName() { return "print_descending"; }
}
