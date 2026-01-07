package chat.server;

import chat.common.*;
import java.io.*;
import java.net.*;
import java.util.List;

/**
 * ChatServer manages the chat server application.
 * Demonstrates polymorphism, encapsulation, and socket programming.
 * This is the main server class that accepts client connections.
 */
public class ChatServer {
    
    private ServerSocket serverSocket;
    private UserRegistry userRegistry;
    private volatile boolean running = true;
    private static final int PORT = 5000;
    
    /**
     * Constructor for chat server
     */
    public ChatServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.userRegistry = new UserRegistry();
        System.out.println("[SERVER] Chat Server started on port " + port);
    }
    
    /**
     * Start the server and accept incoming connections
     */
    public void start() {
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                String clientIP = clientSocket.getInetAddress().getHostAddress();
                System.out.println("[SERVER] New connection attempt from: " + clientIP);
                
                // Handle client in a separate thread
                ClientHandler handler = new ClientHandler(clientSocket, this);
                Thread clientThread = new Thread(handler);
                clientThread.setName("ClientHandler-" + clientIP);
                clientThread.start();
                
            } catch (SocketException e) {
                if (!running) {
                    System.out.println("[SERVER] Server stopped");
                } else {
                    System.err.println("Socket error: " + e.getMessage());
                }
            } catch (IOException e) {
                System.err.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Register a user in the system
     */
    public synchronized void registerUser(String userName, ClientHandler handler) {
        userRegistry.registerUser(userName, handler);
    }
    
    /**
     * Unregister a user from the system
     */
    public synchronized void unregisterUser(String userName) {
        userRegistry.unregisterUser(userName);
    }
    
    /**
     * Check if user exists
     */
    public boolean userExists(String userName) {
        return userRegistry.userExists(userName);
    }
    
    /**
     * Send message to a specific user - overloaded method
     */
    public void sendMessageToUser(String userName, Message message) {
        UserRegistry.ConnectedUser user = userRegistry.getUser(userName);
        if (user != null) {
            user.getHandler().sendMessage(message);
        }
    }
    
    /**
     * Overloaded method to send chat message directly
     */
    public void sendMessageToUser(String userName, String sender, String content) {
        ChatMessage msg = new ChatMessage(sender, userName, content);
        sendMessageToUser(userName, msg);
    }
    
    /**
     * Broadcast user list to all connected clients
     */
    public void broadcastUserList() {
        List<String> users = userRegistry.getAllUserNames();
        UserListMessage msg = new UserListMessage(users);
        
        for (String userName : users) {
            sendMessageToUser(userName, msg);
        }
    }
    
    /**
     * Shutdown the server
     */
    public void shutdown() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing server socket: " + e.getMessage());
        }
    }
    
    /**
     * Get user registry for monitoring
     */
    protected UserRegistry getUserRegistry() {
        return userRegistry;
    }
    
    /**
     * Main method to start the server
     */
    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer(PORT);
            server.start();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
