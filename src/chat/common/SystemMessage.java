package chat.common;

/**
 * SystemMessage represents system notifications (user joined/left).
 * Demonstrates inheritance and polymorphism.
 */
public class SystemMessage extends AbstractMessage {
    
    private static final long serialVersionUID = 1L;
    private String detail;
    
    /**
     * Constructor for system message
     */
    public SystemMessage(String userName, MessageType type, String detail) {
        super("SERVER", userName, "", type);
        this.detail = detail;
    }
    
    /**
     * Get additional detail about the system event
     */
    public String getDetail() {
        return detail;
    }
    
    @Override
    public String toString() {
        return "SystemMessage{" +
                "user=" + recipient +
                ", type=" + messageType +
                ", detail='" + detail + '\'' +
                '}';
    }
}
