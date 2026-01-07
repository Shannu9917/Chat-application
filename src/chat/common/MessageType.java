package chat.common;

/**
 * Enum to represent different types of messages in the chat system.
 * Demonstrates Java enum usage for type safety.
 */
public enum MessageType {
    CHAT,           // Regular chat message
    USER_LIST,      // Server sending list of connected users
    USER_JOINED,    // Notification that a user has joined
    USER_LEFT,      // Notification that a user has left
    CONNECT,        // Client connecting to server
    DISCONNECT,     // Client disconnecting from server
    ACK             // Acknowledgment message
}
