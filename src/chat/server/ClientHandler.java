package chat.server;

import chat.common.*;
import java.io.*;
import java.net.Socket;

/**
 * ClientHandler manages communication with a single client.
 * Demonstrates inheritance, encapsulation, and implements Runnable for threading.
 */
public class ClientHandler implements Runnable {
    
    private Socket socket;
    private String userName;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private ChatServer server;
    private volatile boolean running = true;
    
    /**
     * Constructor for client handler
     */
    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }
    
    /**
     * Get the username of the connected client
     */
    public String getUserName() {
        return userName;
    }
    
    /**
     * Send a message to this client - overloaded method
     */
    public void sendMessage(Message message) {
        try {
            synchronized (output) {
                output.writeObject(message);
                output.flush();
            }
        } catch (IOException e) {
            System.err.println("Error sending message to " + userName + ": " + e.getMessage());
            close();
        }
    }
    
    /**
     * Overloaded method to send a simple chat message
     */
    public void sendMessage(String sender, String content) {
        sendMessage(new ChatMessage(sender, userName, content));
    }
    
    /**
     * Close the connection
     */
    public void close() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Main run method for handling client communication
     */
    @Override
    public void run() {
        try {
            // Initialize streams - output first to avoid deadlock
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            
            // Read connection message
            Message message = (Message) input.readObject();
            
            if (message instanceof ConnectionMessage) {
                ConnectionMessage connMsg = (ConnectionMessage) message;
                if (connMsg.isConnecting()) {
                    userName = connMsg.getSender();
                    server.registerUser(userName, this);
                    System.out.println("[SERVER] User connected: " + userName);
                    
                    // Notify all clients about new user list
                    server.broadcastUserList();
                }
            }
            
            // Listen for incoming messages
            while (running) {
                try {
                    message = (Message) input.readObject();
                    
                    if (message instanceof ChatMessage) {
                        handleChatMessage((ChatMessage) message);
                    } else if (message instanceof ConnectionMessage) {
                        ConnectionMessage connMsg = (ConnectionMessage) message;
                        if (!connMsg.isConnecting()) {
                            running = false;
                            break;
                        }
                    }
                } catch (EOFException e) {
                    // Client disconnected
                    running = false;
                    break;
                }
            }
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error in client handler: " + e.getMessage());
        } finally {
            if (userName != null) {
                server.unregisterUser(userName);
                server.broadcastUserList();
                System.out.println("[SERVER] User disconnected: " + userName);
            }
            close();
        }
    }
    
    /**
     * Handle incoming chat message
     */
    private void handleChatMessage(ChatMessage msg) {
        String recipient = msg.getRecipient();
        
        if (server.userExists(recipient)) {
            ChatMessage forwardMsg = new ChatMessage(msg.getSender(), recipient, msg.getContent());
            server.sendMessageToUser(recipient, forwardMsg);
            System.out.println("[MESSAGE] " + msg.getSender() + " -> " + recipient + ": " + msg.getContent());
        } else {
            System.out.println("[ERROR] Recipient not found: " + recipient);
        }
    }
}
