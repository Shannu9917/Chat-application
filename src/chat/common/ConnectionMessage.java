package chat.common;

/**
 * ConnectionMessage represents connection requests.
 * Demonstrates polymorphism - different behavior for same interface.
 */
public class ConnectionMessage extends AbstractMessage {
    
    private static final long serialVersionUID = 1L;
    private boolean isConnect;
    
    /**
     * Constructor for connection message
     */
    public ConnectionMessage(String userName, boolean isConnect) {
        super(userName, isConnect ? MessageType.CONNECT : MessageType.DISCONNECT);
        this.isConnect = isConnect;
    }
    
    /**
     * Check if this is a connect or disconnect message
     */
    public boolean isConnecting() {
        return isConnect;
    }
    
    @Override
    public String toString() {
        return "ConnectionMessage{" +
                "user=" + sender +
                ", action=" + (isConnect ? "CONNECT" : "DISCONNECT") +
                '}';
    }
}
