package server.registry;

import common.registry.RequestFactory;
import common.request.*;
import common.model.Product;
import server.parser.ProductParser;
import server.storage.DatabaseManager;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RequestFactories {

    public static RequestFactory help() {
        return HelpRequest::new;
    }

    public static RequestFactory info() {
        return InfoRequest::new;
    }

    public static RequestFactory show() {
        return ShowRequest::new;
    }

    public static RequestFactory clear() {
        return ClearRequest::new;
    }

    public static RequestFactory printDescending() {
        return PrintDescendingRequest::new;
    }

    public static RequestFactory printUniqueCost() {
        return PrintUniqueCostRequest::new;
    }

    public static RequestFactory add() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.startsWith("{")) {
                    return new AddRequest(args);
                }
                System.err.println("  add supports only string format: add {name='...', ...}");
                return null;
            }
        };
    }

    public static RequestFactory removeById() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                try {
                    return new RemoveByIdRequest(Long.parseLong(args));
                } catch (NumberFormatException e) {
                    System.err.println("  Invalid ID for remove_by_id");
                    return null;
                }
            }
        };
    }

    public static RequestFactory filterByManufacturer() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.isEmpty()) {
                    System.err.println("  Specify manufacturer name");
                    return null;
                }
                return new FilterByManufacturerRequest(args);
            }
        };
    }

    public static RequestFactory addIfMax() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.startsWith("{")) {
                    return new AddIfMaxRequest(args);
                }
                return null;
            }
        };
    }

    public static RequestFactory addIfMin() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.startsWith("{")) {
                    return new AddIfMinRequest(args);
                }
                return null;
            }
        };
    }

    public static RequestFactory removeGreater() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.startsWith("{")) {
                    return new RemoveGreaterRequest(args);
                }
                return null;
            }
        };
    }

    public static RequestFactory update() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                String[] parts = args.split(" ", 2);
                if (parts.length < 2) {
                    System.err.println("  Format: update <id> {name='...', ...}");
                    return null;
                }
                try {
                    long id = Long.parseLong(parts[0]);
                    if (parts[1].startsWith("{")) {
                        try {
                            Product product = ProductParser.parseFromString(parts[1]);
                            return new UpdateRequest(id, product);
                        } catch (ProductParser.ParseException e) {
                            System.err.println("  Parse error: " + e.getMessage());
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("  Invalid ID for update");
                }
                return null;
            }
        };
    }

    public static RequestFactory executeScript() {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                if (args.isEmpty()) {
                    System.err.println("  Specify file name");
                    return null;
                }
                String content = readScriptFile(args);
                if (content.isEmpty()) {
                    return null;
                }
                return new ExecuteScriptRequest(content);
            }
        };
    }

    public static RequestFactory login(DatabaseManager dbManager) {
        return new RequestFactory() {
            @Override
            public Request create() {
                return null;
            }

            @Override
            public Request create(String args) {
                boolean isRegister = args != null && args.equals("register");
                return new LoginRequest(isRegister);
            }
        };
    }

    private static String readScriptFile(String fileName) {
        StringBuilder content = new StringBuilder();
        try (Scanner scanner = new Scanner(new File(fileName))) {
            while (scanner.hasNextLine()) {
                content.append(scanner.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            System.err.println("  File not found: " + fileName);
            return "";
        }
        return content.toString();
    }
}