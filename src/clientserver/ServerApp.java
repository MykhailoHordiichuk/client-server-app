package clientserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerApp {

    static final Map<String, ActiveConnection> ACTIVE = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int port = 1234;
        System.out.println("[SERVER] Starting on port " + port + "...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();

                String clientName = NameGenerator.nextClientName();
                ActiveConnection info = new ActiveConnection(clientName, LocalDateTime.now(), clientSocket);
                ACTIVE.put(clientName, info);

                System.out.println("[SERVER] " + clientName + " successfully connected");

                Thread t = new Thread(new ClientHandler(clientName, clientSocket));
                t.setDaemon(true);
                t.start();
            }
        } catch (IOException e) {
            System.err.println("[SERVER] Error: " + e.getMessage());
        }
    }
}