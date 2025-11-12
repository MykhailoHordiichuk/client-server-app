package clientserver;

import java.net.Socket;
import java.time.LocalDateTime;

public class ActiveConnection {
    private final String name;
    private final LocalDateTime connectedAt;
    private final Socket socket;

    public ActiveConnection(String name, LocalDateTime connectedAt, Socket socket) {
        this.name = name;
        this.connectedAt = connectedAt;
        this.socket = socket;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getConnectedAt() {
        return connectedAt;
    }

    public Socket getSocket() {
        return socket;
    }
}