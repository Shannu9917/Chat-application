package chat.server;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * UserRegistry manages the list of connected users.
 * Demonstrates encapsulation and thread-safe operations.
 */
public class UserRegistry {
    
    private final List<ConnectedUser> users;
    private final Object lock = new Object();
    
    /**
     * Constructor initializing thread-safe user list
     */
    public UserRegistry() {
        this.users = new CopyOnWriteArrayList<>();
    }
    
    /**
     * Register a new user
     */
    public void registerUser(String userName, ClientHandler handler) {
        synchronized (lock) {
            users.add(new ConnectedUser(userName, handler));
        }
    }
    
    /**
     * Unregister a user
     */
    public void unregisterUser(String userName) {
        synchronized (lock) {
            users.removeIf(u -> u.getUserName().equals(userName));
        }
    }
    
    /**
     * Get all connected user names
     */
    public List<String> getAllUserNames() {
        synchronized (lock) {
            List<String> names = new ArrayList<>();
            for (ConnectedUser user : users) {
                names.add(user.getUserName());
            }
            return names;
        }
    }
    
    /**
     * Get a user by name - overloaded method for finding users
     */
    public ConnectedUser getUser(String userName) {
        synchronized (lock) {
            for (ConnectedUser user : users) {
                if (user.getUserName().equals(userName)) {
                    return user;
                }
            }
            return null;
        }
    }
    
    /**
     * Check if user exists
     */
    public boolean userExists(String userName) {
        return getUser(userName) != null;
    }
    
    /**
     * Get total number of connected users
     */
    public int getUserCount() {
        return users.size();
    }
    
    /**
     * Inner class representing a connected user
     * Demonstrates encapsulation
     */
    public static class ConnectedUser {
        private final String userName;
        private final ClientHandler handler;
        private final long connectedTime;
        
        /**
         * Constructor for connected user
         */
        public ConnectedUser(String userName, ClientHandler handler) {
            this.userName = userName;
            this.handler = handler;
            this.connectedTime = System.currentTimeMillis();
        }
        
        public String getUserName() {
            return userName;
        }
        
        public ClientHandler getHandler() {
            return handler;
        }
        
        public long getConnectedTime() {
            return connectedTime;
        }
    }
}
