package backend.networks;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class NetworkClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private Consumer<String> messageHandler;
    private boolean running = true;

    public NetworkClient(String host, int port, Consumer<String> handler) throws IOException {
        this.socket = new Socket(host, PORT);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.messageHandler = handler;

        new Thread(this::listen).start();
    }

    // Default constructor for local tests
    public static final int PORT = 5000;

    public NetworkClient(Consumer<String> handler) throws IOException {
        this("localhost", PORT, handler);
    }

    private void listen() {
        try {
            String line;
            while (running && (line = in.readLine()) != null) {
                if (messageHandler != null) {
                    messageHandler.accept(line);
                }
            }
        } catch (IOException e) {
            if (running)
                System.err.println("Network error: " + e.getMessage());
        } finally {
            close();
        }
    }

    public void setMessageHandler(Consumer<String> handler) {
        this.messageHandler = handler;
    }

    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void close() {
        running = false;
        try {
            if (socket != null)
                socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
