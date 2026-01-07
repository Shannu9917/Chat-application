package chat.client;

import chat.common.*;

/**
 * ChatController manages the communication between GUI and server.
 * Demonstrates encapsulation and single responsibility principle.
 */
public class ChatController {
    
    private ClientConnection connection;
    private String currentUser;
    
    /**
     * Constructor for chat controller
     */
    public ChatController(String userName) {
        this.currentUser = userName;
    }
    
    /**
     * Connect to the server
     */
    public boolean connect(String host, int port) {
        connection = new ClientConnection(host, port, currentUser);
        return connection.connect();
    }
    
    /**
     * Send a message to another user - overloaded method
     */
    public void sendMessage(String recipient, String content) {
        if (connection != null && connection.isConnected()) {
            ChatMessage msg = new ChatMessage(currentUser, recipient, content);
            connection.sendMessage(msg);
        }
    }
    
    /**
     * Overloaded method to send through connection object
     */
    public void sendMessage(Message message) {
        if (connection != null && connection.isConnected()) {
            connection.sendMessage(message);
        }
    }
    
    /**
     * Get current connection
     */
    public ClientConnection getConnection() {
        return connection;
    }
    
    /**
     * Get current user name
     */
    public String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return connection != null && connection.isConnected();
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        if (connection != null) {
            connection.disconnect();
        }
    }
}
