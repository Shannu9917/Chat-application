package chat.common;

import java.util.ArrayList;
import java.util.List;

/**
 * UserListMessage represents a message containing the list of connected users.
 * Demonstrates inheritance and composition patterns.
 */
public class UserListMessage extends AbstractMessage {
    
    private static final long serialVersionUID = 1L;
    private List<String> userList;
    
    /**
     * Constructor for user list message
     */
    public UserListMessage(List<String> userList) {
        super("SERVER", "", MessageType.USER_LIST);
        this.userList = new ArrayList<>(userList);
    }
    
    /**
     * Get the list of users
     */
    public List<String> getUserList() {
        return new ArrayList<>(userList);
    }
    
    @Override
    public String toString() {
        return "UserListMessage{" +
                "users=" + userList.size() +
                ", timestamp=" + timestamp +
                '}';
    }
}
