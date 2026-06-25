package client.network;

import common.request.Request;
import common.response.Response;
import java.io.*;
import java.net.Socket;

public class TcpClient {
    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public TcpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket(host, port);
        socket.setKeepAlive(true);
        socket.setTcpNoDelay(true);
        socket.setSoTimeout(30000);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        System.out.println("Connection established");
    }

    public Response sendRequest(Request request) throws IOException, ClassNotFoundException {
        System.out.println("Sending command: " + request.getCommandType());

        out.writeObject(request);
        out.flush();
        System.out.println("Command sent, waiting for response...");

        Response response = (Response) in.readObject();
        System.out.println("Response received");
        return response;
    }

    public void disconnect() {
        try { if (in != null) in.close(); } catch (IOException e) {}
        try { if (out != null) out.close(); } catch (IOException e) {}
        try { if (socket != null) socket.close(); } catch (IOException e) {}
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public String getHost() { return host; }
    public int getPort() { return port; }
}