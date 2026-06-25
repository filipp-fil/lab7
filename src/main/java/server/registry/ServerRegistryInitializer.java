package server.registry;

import common.registry.CommandRegistry;
import common.request.CommandType;
import server.collection.CollectionManager;
import server.command.*;
import server.storage.DatabaseManager;

public class ServerRegistryInitializer {

    public static CommandRegistry initialize(CollectionManager collectionManager, DatabaseManager dbManager) {
        CommandRegistry registry = new CommandRegistry();

        registry.register("help", RequestFactories.help(), new HelpCommand(registry), CommandType.HELP);
        registry.register("info", RequestFactories.info(), new InfoCommand(collectionManager), CommandType.INFO);
        registry.register("show", RequestFactories.show(), new ShowCommand(collectionManager), CommandType.SHOW);
        registry.register("clear", RequestFactories.clear(), new ClearCommand(collectionManager), CommandType.CLEAR);
        registry.register("print_descending", RequestFactories.printDescending(), new PrintDescendingCommand(collectionManager), CommandType.PRINT_DESCENDING);
        registry.register("print_unique_manufacture_cost", RequestFactories.printUniqueCost(), new PrintUniqueCostCommand(collectionManager), CommandType.PRINT_UNIQUE_COST);
        registry.register("add", RequestFactories.add(), new AddCommand(collectionManager), CommandType.ADD);
        registry.register("update", RequestFactories.update(), new UpdateCommand(collectionManager), CommandType.UPDATE);
        registry.register("remove_by_id", RequestFactories.removeById(), new RemoveByIdCommand(collectionManager), CommandType.REMOVE_BY_ID);
        registry.register("add_if_max", RequestFactories.addIfMax(), new AddIfMaxCommand(collectionManager), CommandType.ADD_IF_MAX);
        registry.register("add_if_min", RequestFactories.addIfMin(), new AddIfMinCommand(collectionManager), CommandType.ADD_IF_MIN);
        registry.register("remove_greater", RequestFactories.removeGreater(), new RemoveGreaterCommand(collectionManager), CommandType.REMOVE_GREATER);
        registry.register("filter_by_manufacturer", RequestFactories.filterByManufacturer(), new FilterByManufacturerCommand(collectionManager), CommandType.FILTER_BY_MANUFACTURER);
        registry.register("execute_script", RequestFactories.executeScript(), new ExecuteScriptCommand(registry), CommandType.EXECUTE_SCRIPT);
        registry.register("login", RequestFactories.login(dbManager), new LoginCommand(dbManager), CommandType.LOGIN);

        return registry;
    }
}