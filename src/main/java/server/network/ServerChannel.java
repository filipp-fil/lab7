package server.network;

import common.registry.CommandRegistry;
import common.request.LoginRequest;
import common.request.Request;
import common.response.Response;
import server.storage.DatabaseManager;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.ForkJoinPool;

public class ServerChannel {
    private final int port;
    private final CommandRegistry registry;
    private final DatabaseManager dbManager;
    private ServerSocket serverSocket;
    private boolean running;
    private final ForkJoinPool readPool = new ForkJoinPool(4);
    private final ForkJoinPool processPool = new ForkJoinPool(4);

    public ServerChannel(int port, CommandRegistry registry, DatabaseManager dbManager) {
        this.port = port;
        this.registry = registry;
        this.dbManager = dbManager;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        System.out.println("Server started on port " + port);
        System.out.println("Waiting for connections...");

        while (running) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    private void handleClient(Socket clientSocket) {
        try {
            clientSocket.setSoTimeout(600000);

            try (ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
                 ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {

                while (true) {
                    try {
                        Request request = (Request) ois.readObject();

                        if (request == null) break;

                        System.out.println("Received command: " + request.getCommandType() +
                                " from user: " + request.getLogin());

                        if (!(request instanceof LoginRequest)) {
                            if (request.getLogin() == null || request.getPassword() == null) {
                                oos.writeObject(Response.error("Authentication required"));
                                oos.flush();
                                continue;
                            }

                            var userIdOpt = dbManager.authenticate(request.getLogin(), request.getPassword());
                            if (userIdOpt.isEmpty()) {
                                oos.writeObject(Response.error("Invalid login or password"));
                                oos.flush();
                                continue;
                            }

                            request.setUserId(userIdOpt.get());
                        }

                        Response response = registry.execute(request);

                        if (response == null) {
                            response = Response.error("Command returned null");
                        }

                        oos.writeObject(response);
                        oos.flush();
                        System.out.println("Response sent");

                    } catch (SocketTimeoutException e) {
                        System.out.println("Client timeout");
                        break;
                    } catch (EOFException e) {
                        System.out.println("Client disconnected");
                        break;
                    } catch (Exception e) {
                        System.err.println("Processing error: " + e.getMessage());
                        e.printStackTrace();
                        try {
                            oos.writeObject(Response.error("Server error: " + e.getMessage()));
                            oos.flush();
                        } catch (Exception ex) {
                            System.err.println("Failed to send error: " + ex.getMessage());
                        }
                        break;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Client handling error: " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
        readPool.shutdown();
        processPool.shutdown();
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {}
    }
}