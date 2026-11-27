package server;

import common.Message;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Server {
    private static final int PORT = 12346; // Port changed to 12346
    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        System.out.println("[-] LAN Notice Server starting on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("[+] New client connected: " + socket.getInetAddress());
                ClientHandler clientHandler = new ClientHandler(socket);
                clientHandlers.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("[!] Server exception: " + e.getMessage());
        }
    }

    public static void broadcast(Message message, ClientHandler excludeClient) {
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client != excludeClient) {
                    client.sendMessage(message);
                }
            }
        }
    }

    public static List<String> getOnlineUsernames() {
        List<String> users = new ArrayList<>();
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (client.getUsername() != null) {
                    users.add(client.getUsername());
                }
            }
        }
        return users;
    }

    public static void broadcastUserList() {
        List<String> users = getOnlineUsernames();
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        Message userListMsg = new Message("Server", "ALL", "User list update", "USER_LIST", time);
        userListMsg.setUserList(users);

        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                client.sendMessage(userListMsg);
            }
        }
    }

    public static void sendPrivateMessage(Message message) {
        String recipient = message.getRecipient();
        synchronized (clientHandlers) {
            for (ClientHandler client : clientHandlers) {
                if (recipient.equals(client.getUsername())) {
                    client.sendMessage(message);
                    break;
                }
            }
        }
    }

    public static void removeClient(ClientHandler clientHandler) {
        clientHandlers.remove(clientHandler);
        System.out.println("[-] Client disconnected.");
        broadcastUserList();
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            Message loginMsg = (Message) in.readObject();
            this.username = loginMsg.getSender();
            System.out.println("[INFO] User logged in: " + username);

            String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
            Message joinNotice = new Message("Server", "ALL", username + " joined the LAN network.", "BROADCAST", time);
            Server.broadcast(joinNotice, this);
            Server.broadcastUserList();

            Message message;
            while ((message = (Message) in.readObject()) != null) {
                System.out.println("[MSG] From " + message.getSender() + " to " + message.getRecipient() + ": " + message.getContent());
                
                if ("PRIVATE".equalsIgnoreCase(message.getType())) {
                    Server.sendPrivateMessage(message);
                    this.sendMessage(message);
                } else {
                    Server.broadcast(message, this);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // Client disconnected
        } finally {
            Server.removeClient(this);
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}