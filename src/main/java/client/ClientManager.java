package client;

import client.console.ConsoleReader;
import client.network.TcpClient;
import common.request.*;
import common.response.Response;

public class ClientManager {
    private final TcpClient client;
    private final ConsoleReader console;
    private final ClientCommandRegistry commandRegistry;
    private boolean running;
    private boolean authenticated;
    private String currentLogin;
    private String currentPassword;
    private int currentUserId = -1;

    public ClientManager(String host, int port) {
        this.client = new TcpClient(host, port);
        this.console = new ConsoleReader();
        this.commandRegistry = new ClientCommandRegistry();
        this.running = true;
        this.authenticated = false;
    }

    private void tryConnect() {
        int attempts = 0;
        while (!client.isConnected() && running) {
            try {
                client.connect();
                System.out.println("Connected to server " + client.getHost() + ":" + client.getPort());
            } catch (Exception e) {
                attempts++;
                System.err.println("Server unavailable. Attempt " + attempts + "...");
                try { Thread.sleep(3000); } catch (InterruptedException ie) {}
            }
        }
    }

    private boolean authenticate() {
        System.out.println("\n=== AUTHENTICATION ===");
        System.out.print("Login: ");
        String login = console.readLine();
        System.out.print("Password: ");
        String password = console.readLine();
        System.out.println("1 - Login");
        System.out.println("2 - Register");
        System.out.println("3 - Reset password");
        System.out.print("Choice: ");
        String choice = console.readLine();

        try {
            LoginRequest loginReq;
            if ("3".equals(choice)) {
                loginReq = new LoginRequest(false);
                loginReq.setResetPassword(true);
                loginReq.setSecretQuestion(selectSecretQuestion());
                loginReq.setSecretAnswer(console.readLine("Secret answer: "));
                loginReq.setNewPassword(console.readLine("New password: "));
            } else {
                boolean isRegister = "2".equals(choice);
                loginReq = new LoginRequest(isRegister);
                if (isRegister) {
                    loginReq.setSecretQuestion(selectSecretQuestion());
                    loginReq.setSecretAnswer(console.readLine("Secret answer: "));
                }
            }
            loginReq.setCredentials(login, password);

            Response response = client.sendRequest(loginReq);

            if (response.isSuccess()) {
                authenticated = true;
                currentLogin = login;
                currentPassword = password;
                currentUserId = response.getUserId();

                System.out.println(response.getMessage());
                return true;
            } else {
                System.err.println(response.getMessage());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private String selectSecretQuestion() {
        System.out.println("Select secret question:");
        System.out.println("1 - Mother's maiden name");
        System.out.println("2 - First school number");
        System.out.println("3 - Favorite animal");
        String choice = console.readLine();
        switch (choice) {
            case "1": return "MOTHER_MAIDEN_NAME";
            case "2": return "FIRST_SCHOOL";
            case "3": return "FAVORITE_ANIMAL";
            default: return "MOTHER_MAIDEN_NAME";
        }
    }

    public void start() {
        System.out.println("Client started. Connecting to " + client.getHost() + ":" + client.getPort());
        try {
            tryConnect();
            if (!client.isConnected()) {
                System.err.println("Failed to connect to server");
                return;
            }
            while (!authenticated) {
                authenticate();
            }
            while (running) {
                System.out.print("\n> ");
                String input = console.readLine();
                if (input == null) continue;
                input = input.trim();
                if (input.isEmpty()) continue;
                if (input.equalsIgnoreCase("exit")) {
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                }
                processCommand(input);
            }
        } finally {
            client.disconnect();
            console.close();
        }
    }

    private void processCommand(String input) {
        String[] parts = input.split(" ", 2);
        String cmd = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";
        try {
            if (!client.isConnected()) {
                System.err.println("Connection lost");
                return;
            }
            Request request = commandRegistry.buildRequest(cmd, args, console);
            if (request == null) {
                System.err.println("Unknown command. Type 'help'");
                return;
            }
            request.setCredentials(currentLogin, currentPassword);
            request.setUserId(currentUserId);

            Response response = client.sendRequest(request);
            handleResponse(response);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleResponse(Response response) {
        if (!response.isSuccess()) {
            System.err.println("Error: " + response.getMessage());
            return;
        }
        if (response.getMessage() != null) {
            System.out.println(response.getMessage());
        }
        if (response.getProducts() != null) {
            response.getProducts().forEach(System.out::println);
        }
        if (response.getProduct() != null) {
            System.out.println(response.getProduct());
        }
    }
}