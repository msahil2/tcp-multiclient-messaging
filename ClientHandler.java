import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.IOException;

public class ClientHandler implements Runnable {

    private Socket socket;
    private int clientId;
    private PrintWriter out;
    private BufferedReader in;
    private Server server;

    public ClientHandler(Socket socket, int clientId, Server server) {
        this.socket = socket;
        this.clientId = clientId;
        this.server = server;
    }

    public int getClientId() {
        return clientId;
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void sendDeleteNotice() {
        sendMessage("[SERVER] Previous message expired and deleted");
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            sendMessage("Connected to server. Your ID: " + clientId);

            String message;
            while ((message = in.readLine()) != null) {
                server.handleClientMessage(clientId, message);
            }

        } catch (IOException e) {
            System.out.println("Client " + clientId + " disconnected");
        } finally {
            server.removeClient(clientId);
        }
    }
}