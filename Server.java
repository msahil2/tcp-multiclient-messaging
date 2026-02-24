import java.net.ServerSocket;
import java.net.Socket;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Server {

    private static final int PORT = 5000;
    private static AtomicInteger clientIdCounter = new AtomicInteger(1);
    private static ConcurrentHashMap<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private static ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(2);

    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }

    public void start() {
        System.out.println("Server started on port " + PORT);
        new Thread(this::handleServerCommands).start();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                int clientId = clientIdCounter.getAndIncrement();

                ClientHandler handler = new ClientHandler(socket, clientId, this);
                clients.put(clientId, handler);
                new Thread(handler).start();

                System.out.println("Client connected with ID: " + clientId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ===== SERVER → CLIENT COMMANDS ===== */
    private void handleServerCommands() {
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
                    scheduleDelete(client);
                } else {
                    System.out.println("Client not found");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ===== CLIENT → CLIENT PRIVATE MESSAGE ===== */
    public void handleClientMessage(int senderId, String message) {
        if (message.startsWith("sendto")) {
            String[] parts = message.split(" ", 3);
            if (parts.length < 3) return;

            int targetId = Integer.parseInt(parts[1]);
            String msg = parts[2];

            ClientHandler target = clients.get(targetId);
            if (target != null) {
                target.sendMessage(
                    "Private from Client " + senderId + ": " + msg
                );
                scheduleDelete(target);
            }
        } else {
            System.out.println("Client " + senderId + " says: " + message);
        }
    }

    private void scheduleDelete(ClientHandler client) {
        scheduler.schedule(
                client::sendDeleteNotice,
                2,
                TimeUnit.MINUTES
        );
    }

    public void removeClient(int clientId) {
        clients.remove(clientId);
        System.out.println("Client " + clientId + " removed");
    }
}