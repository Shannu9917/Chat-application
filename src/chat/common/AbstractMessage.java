package chat.common;

/**
 * Abstract class that provides common functionality for all message types.
 * Demonstrates use of abstract classes and encapsulation.
 */
public abstract class AbstractMessage implements Message {
    
    private static final long serialVersionUID = 1L;
    
    protected String sender;
    protected String recipient;
    protected String content;
    protected MessageType messageType;
    protected long timestamp;
    
    /**
     * Constructor with all parameters - demonstrates constructor overloading
     */
    public AbstractMessage(String sender, String recipient, String content, MessageType messageType) {
        this.sender = sender;
        this.recipient = recipient;
        this.content = content;
        this.messageType = messageType;
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * Overloaded constructor without content - demonstrates method overloading
     */
    public AbstractMessage(String sender, MessageType messageType) {
        this(sender, null, "", messageType);
    }
    
    /**
     * Overloaded constructor without recipient and content
     */
    public AbstractMessage(String sender, String content, MessageType messageType) {
        this(sender, null, content, messageType);
    }
    
    @Override
    public String getSender() {
        return sender;
    }
    
    @Override
    public String getRecipient() {
        return recipient;
    }
    
    @Override
    public String getContent() {
        return content;
    }
    
    @Override
    public MessageType getMessageType() {
        return messageType;
    }
    
    @Override
    public long getTimestamp() {
        return timestamp;
    }
    
    @Override
    public String toString() {
        return "Message{" +
                "sender='" + sender + '\'' +
                ", recipient='" + recipient + '\'' +
                ", content='" + content + '\'' +
                ", type=" + messageType +
                ", timestamp=" + timestamp +
                '}';
    }
}
