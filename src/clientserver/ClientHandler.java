package clientserver;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final String clientName;
    private final Socket socket;

    public ClientHandler(String clientName, Socket socket) {
        this.clientName = clientName;
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            out.println("Welcome, " + clientName + ". Type 'exit' to disconnect.");

            String line;
            while ((line = in.readLine()) != null) {
                if ("exit".equalsIgnoreCase(line.trim())) {
                    out.println("Goodbye, " + clientName + "!");
                    break; // disconnect
                }
                out.println("Echo from server: " + line);
            }
        } catch (IOException io) {
            System.out.println("[SERVER] " + clientName + " connection error: " + io.getMessage());
        } finally {
            ServerApp.ACTIVE.remove(clientName);
            try { socket.close(); } catch (IOException ignored) {}
            System.out.println("[SERVER] " + clientName + " disconnected and removed from active connections");
        }
    }
}