import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

public class Server {

    public static void main(String[] args) {
        int port = 5000;

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);

            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: " + clientSocket.getInetAddress());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}