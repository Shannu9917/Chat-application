package chat.client;

import chat.common.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ChatClientGUI provides the Swing-based user interface for the chat client.
 * Demonstrates GUI design patterns, encapsulation, and event handling.
 */
public class ChatClientGUI extends JFrame implements ClientConnection.MessageListener {
    
    private static final long serialVersionUID = 1L;
    private ChatController controller;
    private String currentUser;
    
    // GUI Components
    private JList<String> userList;
    private DefaultListModel<String> userListModel;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JLabel statusLabel;
    private JLabel selectedUserLabel;
    
    // State
    private String selectedUser;
    private Map<String, StringBuilder> conversations;
    
    /**
     * Constructor for chat client GUI
     */
    public ChatClientGUI(String userName) {
        this.currentUser = userName;
        this.controller = new ChatController(userName);
        this.conversations = new HashMap<>();
        
        initializeGUI();
        setupEventHandlers();
    }
    
    /**
     * Initialize all GUI components
     */
    private void initializeGUI() {
        setTitle("Chat Application - " + currentUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Left panel - User list
        JPanel leftPanel = createLeftPanel();
        
        // Center panel - Chat area
        JPanel centerPanel = createCenterPanel();
        
        // Bottom panel - Message input
        JPanel bottomPanel = createBottomPanel();
        
        // Add panels to main
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        // Status bar
        statusLabel = new JLabel("Connecting...");
        statusLabel.setForeground(Color.RED);
        mainPanel.add(statusLabel, BorderLayout.NORTH);
        
        add(mainPanel);
    }
    
    /**
     * Create left panel with user list
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(150, 0));
        
        // User list title
        JLabel title = new JLabel("Online Users");
        title.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(title, BorderLayout.NORTH);
        
        // User list
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JScrollPane scrollPane = new JScrollPane(userList);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create center panel with chat display
     */
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Selected user label
        selectedUserLabel = new JLabel("Select a user to chat");
        selectedUserLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        selectedUserLabel.setForeground(Color.GRAY);
        panel.add(selectedUserLabel, BorderLayout.NORTH);
        
        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Arial", Font.PLAIN, 11));
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Create bottom panel with message input
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 0));
        
        messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 11));
        messageField.setEnabled(false);
        
        sendButton = new JButton("Send");
        sendButton.setPreferredSize(new Dimension(80, 30));
        sendButton.setEnabled(false);
        
        panel.add(messageField, BorderLayout.CENTER);
        panel.add(sendButton, BorderLayout.EAST);
        
        return panel;
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // User list selection
        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedUser = userList.getSelectedValue();
                if (selectedUser != null && !selectedUser.equals(currentUser)) {
                    selectedUserLabel.setText("Chatting with: " + selectedUser);
                    updateChatDisplay();
                    messageField.setEnabled(true);
                    sendButton.setEnabled(true);
                    messageField.requestFocus();
                } else {
                    selectedUser = null;
                    selectedUserLabel.setText("Cannot chat with yourself");
                    chatArea.setText("");
                    messageField.setEnabled(false);
                    sendButton.setEnabled(false);
                }
            }
        });
        
        // Send button
        sendButton.addActionListener(e -> sendMessage());
        
        // Message field enter key
        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Window close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.disconnect();
                System.exit(0);
            }
        });
    }
    
    /**
     * Send message to selected user
     */
    private void sendMessage() {
        if (selectedUser == null || messageField.getText().trim().isEmpty()) {
            return;
        }
        
        String content = messageField.getText().trim();
        controller.sendMessage(selectedUser, content);
        
        // Display sent message
        String conversation = conversations.getOrDefault(selectedUser, new StringBuilder()).toString();
        conversation += "You: " + content + "\n";
        conversations.put(selectedUser, new StringBuilder(conversation));
        
        chatArea.setText(conversation);
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
        
        messageField.setText("");
        messageField.requestFocus();
    }
    
    /**
     * Update chat display for selected user
     */
    private void updateChatDisplay() {
        if (selectedUser != null) {
            String conversation = conversations.getOrDefault(selectedUser, new StringBuilder()).toString();
            chatArea.setText(conversation);
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        }
    }
    
    /**
     * Handle incoming messages - implements MessageListener interface
     */
    @Override
    public void onMessageReceived(Message message) {
        SwingUtilities.invokeLater(() -> {
            if (message instanceof ChatMessage) {
                handleChatMessage((ChatMessage) message);
            } else if (message instanceof UserListMessage) {
                handleUserListMessage((UserListMessage) message);
            } else if (message instanceof SystemMessage) {
                handleSystemMessage((SystemMessage) message);
            }
        });
    }
    
    /**
     * Handle chat message - overloaded message handler
     */
    private void handleChatMessage(ChatMessage msg) {
        String sender = msg.getSender();
        String content = msg.getContent();
        
        // Add to conversation
        String conversation = conversations.getOrDefault(sender, new StringBuilder()).toString();
        conversation += sender + ": " + content + "\n";
        conversations.put(sender, new StringBuilder(conversation));
        
        // Update display if this user is selected
        if (sender.equals(selectedUser)) {
            updateChatDisplay();
        }
    }
    
    /**
     * Handle user list update
     */
    private void handleUserListMessage(UserListMessage msg) {
        List<String> users = msg.getUserList();
        
        // Update user list
        userListModel.clear();
        for (String user : users) {
            userListModel.addElement(user);
        }
    }
    
    /**
     * Handle system messages
     */
    private void handleSystemMessage(SystemMessage msg) {
        // Can be used for notifications
        System.out.println("[GUI] System: " + msg.getDetail());
    }
    
    /**
     * Handle connection state changes - implements MessageListener interface
     */
    @Override
    public void onConnectionStateChanged(boolean connected) {
        SwingUtilities.invokeLater(() -> {
            if (connected) {
                statusLabel.setText("Connected as: " + currentUser);
                statusLabel.setForeground(Color.GREEN);
            } else {
                statusLabel.setText("Disconnected");
                statusLabel.setForeground(Color.RED);
                messageField.setEnabled(false);
                sendButton.setEnabled(false);
            }
        });
    }
    
    /**
     * Start the chat application
     */
    public void start(String host, int port) {
        setVisible(true);
        
        // Connect to server
        boolean connected = controller.connect(host, port);
        if (connected) {
            // Add this as message listener
            controller.getConnection().addMessageListener(this);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to connect to server at " + host + ":" + port,
                "Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
