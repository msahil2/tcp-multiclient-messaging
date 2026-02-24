import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {

    private static final int PORT = 5000;
    private static AtomicInteger clientIdCounter = new AtomicInteger(1);
    private static ConcurrentHashMap<Integer, ClientHandler> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        System.out.println("Server started on port " + PORT);

        new Thread(Server::handleServerCommands).start();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                int clientId = clientIdCounter.getAndIncrement();

                ClientHandler handler = new ClientHandler(socket, clientId);
                clients.put(clientId, handler);

                new Thread(handler).start();
                System.out.println("Client connected with ID: " + clientId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleServerCommands() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String command;
            while ((command = reader.readLine()) != null) {
                String[] parts = command.split(" ", 3);

                if (parts.length < 3 || !parts[0].equalsIgnoreCase("send")) {
                    System.out.println("Usage: send <clientId> <message>");
                    continue;
                }

                int clientId = Integer.parseInt(parts[1]);
                String message = parts[2];

                ClientHandler client = clients.get(clientId);
                if (client != null) {
                    client.sendMessage("Server: " + message);
                } else {
                    System.out.println("Client not found");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}