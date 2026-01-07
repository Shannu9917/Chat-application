package chat.client;

import javax.swing.*;

/**
 * ChatClient is the entry point for the chat client application.
 * Demonstrates the main method pattern and client initialization.
 */
public class ChatClient {
    
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5000;
    
    /**
     * Main method to start the client
     */
    public static void main(String[] args) {
        // Prompt for username
        String userName = JOptionPane.showInputDialog(
            null,
            "Enter your name:",
            "Chat Application - Login",
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (userName == null || userName.trim().isEmpty()) {
            System.out.println("Username required. Exiting.");
            System.exit(0);
        }
        
        final String finalUserName = userName.trim();
        
        // Get server host and port
        String host = DEFAULT_HOST;
        int port = DEFAULT_PORT;
        
        // Optionally allow custom host input
        String hostInput = JOptionPane.showInputDialog(
            null,
            "Enter server host (or leave blank for localhost):",
            DEFAULT_HOST
        );
        
        if (hostInput != null && !hostInput.trim().isEmpty()) {
            host = hostInput.trim();
        }
        
        final String finalHost = host;
        final int finalPort = port;
        
        // Create and show GUI
        SwingUtilities.invokeLater(() -> {
            ChatClientGUI gui = new ChatClientGUI(finalUserName);
            gui.start(finalHost, finalPort);
        });
    }
}
