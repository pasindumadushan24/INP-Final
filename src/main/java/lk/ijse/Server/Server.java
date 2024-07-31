package lk.ijse.Server;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Server {

    private static final int PORT = 5000;
    private static final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[SERVER] Started on port " + PORT);
            System.out.println("[SERVER] Waiting for clients...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[SERVER] New client connected: " + socket.getInetAddress());

                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                new Thread(handler).start();
            }

        } catch (IOException e) {
            System.out.println("[SERVER] Error: " + e.getMessage());
        }
    }

    // Inner class to handle client communication
    static class ClientHandler implements Runnable {
        private Socket socket;
        private DataInputStream in;
        private DataOutputStream out;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                this.in = new DataInputStream(socket.getInputStream());
                this.out = new DataOutputStream(socket.getOutputStream());

                // First message is username
                this.username = in.readUTF();
                broadcast("[SERVER] " + username + " joined the chat");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String type = in.readUTF();
                    if (type.equals("TEXT")) {
                        String message = in.readUTF();
                        broadcast(username + ": " + message);
                    }
                }
            } catch (IOException e) {
                System.out.println("[SERVER] " + username + " disconnected");
                clients.remove(this);
                broadcast("[SERVER] " + username + " left the chat");
            }
        }

        private void send(String message) {
            try {
                out.writeUTF("TEXT");
                out.writeUTF(message);
                out.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private void broadcast(String message) {
            synchronized (clients) {
                for (ClientHandler c : clients) {
                    c.send(message);
                }
            }
        }
    }
}
