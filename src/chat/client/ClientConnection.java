package chat.client;

import chat.common.*;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * ClientConnection manages socket communication with the server.
 * Demonstrates encapsulation and implements Runnable for receiving messages.
 */
public class ClientConnection implements Runnable {
    
    private Socket socket;
    private String userName;
    private String host;
    private int port;
    private ObjectInputStream input;
    private ObjectOutputStream output;
    private volatile boolean connected = false;
    private volatile boolean running = false;
    private List<MessageListener> listeners;
    
    /**
     * Interface for listening to incoming messages
     */
    public interface MessageListener {
        void onMessageReceived(Message message);
        void onConnectionStateChanged(boolean connected);
    }
    
    /**
     * Constructor for client connection
     */
    public ClientConnection(String host, int port, String userName) {
        this.host = host;
        this.port = port;
        this.userName = userName;
        this.listeners = new ArrayList<>();
    }
    
    /**
     * Add a message listener
     */
    public void addMessageListener(MessageListener listener) {
        listeners.add(listener);
    }
    
    /**
     * Remove a message listener
     */
    public void removeMessageListener(MessageListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * Notify all listeners about message
     */
    private void notifyListenersMessage(Message msg) {
        for (MessageListener listener : listeners) {
            listener.onMessageReceived(msg);
        }
    }
    
    /**
     * Notify all listeners about connection state
     */
    private void notifyListenersConnectionState(boolean connected) {
        for (MessageListener listener : listeners) {
            listener.onConnectionStateChanged(connected);
        }
    }
    
    /**
     * Connect to the server
     */
    public synchronized boolean connect() {
        try {
            socket = new Socket(host, port);
            
            // Initialize streams - output first to avoid deadlock
            output = new ObjectOutputStream(socket.getOutputStream());
            output.flush();
            input = new ObjectInputStream(socket.getInputStream());
            
            // Send connection message
            ConnectionMessage connMsg = new ConnectionMessage(userName, true);
            output.writeObject(connMsg);
            output.flush();
            
            connected = true;
            running = true;
            
            // Start listening thread
            Thread listenerThread = new Thread(this);
            listenerThread.setName("ClientListener-" + userName);
            listenerThread.start();
            
            System.out.println("[CLIENT] Connected to server as: " + userName);
            notifyListenersConnectionState(true);
            
            return true;
        } catch (IOException e) {
            System.err.println("[CLIENT] Connection failed: " + e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Send a message to the server - overloaded method
     */
    public void sendMessage(Message message) {
        if (!connected) {
            System.err.println("[CLIENT] Not connected to server");
            return;
        }
        
        try {
            synchronized (output) {
                output.writeObject(message);
                output.flush();
            }
        } catch (IOException e) {
            System.err.println("[CLIENT] Error sending message: " + e.getMessage());
            disconnect();
        }
    }
    
    /**
     * Overloaded method to send chat message
     */
    public void sendMessage(String recipient, String content) {
        ChatMessage msg = new ChatMessage(userName, recipient, content);
        sendMessage(msg);
    }
    
    /**
     * Receive messages from server
     */
    @Override
    public void run() {
        try {
            while (running && connected) {
                try {
                    Message message = (Message) input.readObject();
                    notifyListenersMessage(message);
                } catch (EOFException e) {
                    // Server closed connection
                    running = false;
                    connected = false;
                    notifyListenersConnectionState(false);
                    break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            if (running) {
                System.err.println("[CLIENT] Error receiving message: " + e.getMessage());
            }
            connected = false;
            notifyListenersConnectionState(false);
        } finally {
            closeStreams();
        }
    }
    
    /**
     * Disconnect from server
     */
    public synchronized void disconnect() {
        if (connected) {
            try {
                // Send disconnect message
                ConnectionMessage disconnMsg = new ConnectionMessage(userName, false);
                output.writeObject(disconnMsg);
                output.flush();
            } catch (IOException e) {
                // Ignore error on disconnect
            }
            
            running = false;
            connected = false;
            closeStreams();
            notifyListenersConnectionState(false);
            System.out.println("[CLIENT] Disconnected from server");
        }
    }
    
    /**
     * Close all streams
     */
    private void closeStreams() {
        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("[CLIENT] Error closing streams: " + e.getMessage());
        }
    }
    
    /**
     * Check if connected
     */
    public boolean isConnected() {
        return connected;
    }
}
