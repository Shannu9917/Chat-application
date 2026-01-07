package chat.common;

import java.io.Serializable;

/**
 * Message interface demonstrating the use of interfaces for polymorphism.
 * This defines the contract for all message types in the chat application.
 */
public interface Message extends Serializable {
    
    /**
     * Get the sender of the message
     */
    String getSender();
    
    /**
     * Get the recipient of the message
     */
    String getRecipient();
    
    /**
     * Get the content of the message
     */
    String getContent();
    
    /**
     * Get the type of message
     */
    MessageType getMessageType();
    
    /**
     * Get timestamp of when message was created
     */
    long getTimestamp();
}
