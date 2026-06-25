package client.command;

import client.console.ConsoleReader;
import common.request.Request;
import common.request.UpdateRequest;

public class UpdateClientCommand implements ClientCommand {
    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Specify product ID");
            return null;
        }
        int firstSpace = args.indexOf(" ");
        if (firstSpace > 0) {
            try {
                long id = Long.parseLong(args.substring(0, firstSpace));
                String productData = args.substring(firstSpace + 1).trim();
                if (productData.startsWith("{")) {
                    return new UpdateRequest(id, productData);
                } else {
                    System.out.println("Enter new product data (ID " + id + " will be kept):");
                    return new UpdateRequest(id, console.readProduct());
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid ID format");
                return null;
            }
        } else {
            try {
                long id = Long.parseLong(args);
                System.out.println("Enter new product data (ID " + id + " will be kept):");
                return new UpdateRequest(id, console.readProduct());
            } catch (NumberFormatException e) {
                System.err.println("Invalid ID format");
                return null;
            }
        }
    }

    @Override
    public String getName() { return "update"; }

    @Override
    public String getDescription() { return "update product"; }
}