package chat.common;

/**
 * ChatMessage represents a direct message between two users.
 * Demonstrates inheritance from abstract class.
 */
public class ChatMessage extends AbstractMessage {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Constructor for chat message
     */
    public ChatMessage(String sender, String recipient, String content) {
        super(sender, recipient, content, MessageType.CHAT);
    }
    
    @Override
    public String toString() {
        return "ChatMessage{" +
                "from=" + sender +
                ", to=" + recipient +
                ", msg='" + content + '\'' +
                ", time=" + timestamp +
                '}';
    }
}
