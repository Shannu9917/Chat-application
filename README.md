# Chat Application - Java Swing Socket Programming

A simple GUI-based chat application built with Java Swing and Socket programming. This project demonstrates core Java OOP concepts and provides a complete client-server chat system.

## Features

- **GUI-based Interface**: Built with Java Swing for an intuitive user experience
- **Socket Programming**: Uses TCP sockets for reliable client-server communication
- **User List**: Server maintains and broadcasts list of connected users
- **Direct Messaging**: Select any available user and send messages directly
- **No Authentication**: Simple connection with just a username
- **Multi-threaded**: Handles multiple concurrent clients efficiently
- **Object Serialization**: Messages are serialized Java objects for easy communication

## OOP Concepts Demonstrated

### 1. **Interfaces**
- `Message` interface: Defines contract for all message types

### 2. **Abstract Classes**
- `AbstractMessage`: Base class implementing Message interface with common functionality

### 3. **Inheritance**
- `ChatMessage`: Extends AbstractMessage for direct messages
- `UserListMessage`: Extends AbstractMessage for user list broadcasts
- `SystemMessage`: Extends AbstractMessage for system notifications
- `ConnectionMessage`: Extends AbstractMessage for connection management

### 4. **Polymorphism**
- Message types implement Message interface differently
- Overridden methods behave differently in each class
- Runtime polymorphism through interface references

### 5. **Method Overloading**
- `AbstractMessage` constructors with different parameter combinations
- `sendMessage()` methods with different parameter types
- `getUser()` methods with different search criteria

### 6. **Encapsulation**
- Private fields with public getter methods
- UserRegistry manages user list safely
- ClientHandler manages individual client connections
- ChatController encapsulates client-side logic

### 7. **Composition**
- ChatClientGUI uses ChatController
- ChatController uses ClientConnection
- UserRegistry manages ConnectedUser objects

## Project Structure

```
Chat-application/
├── src/
│   └── chat/
│       ├── common/          # Shared classes and interfaces
│       │   ├── Message.java
│       │   ├── MessageType.java
│       │   ├── AbstractMessage.java
│       │   ├── ChatMessage.java
│       │   ├── UserListMessage.java
│       │   ├── SystemMessage.java
│       │   └── ConnectionMessage.java
│       ├── server/          # Server-side code
│       │   ├── ChatServer.java
│       │   ├── ClientHandler.java
│       │   └── UserRegistry.java
│       └── client/          # Client-side code
│           ├── ChatClient.java
│           ├── ChatClientGUI.java
│           ├── ChatController.java
│           └── ClientConnection.java
├── bin/                     # Compiled .class files
├── build.bat               # Build script
├── run_server.bat          # Server startup script
├── run_client.bat          # Client startup script
└── README.md              # This file
```

## Class Descriptions

### Common Package

#### Message Interface
- Defines the contract for all message types
- Methods: `getSender()`, `getRecipient()`, `getContent()`, `getMessageType()`, `getTimestamp()`

#### AbstractMessage Class
- Implements Message interface
- Provides common implementation for all messages
- Contains overloaded constructors demonstrating method overloading
- Fields: `sender`, `recipient`, `content`, `messageType`, `timestamp`

#### Concrete Message Classes
- **ChatMessage**: Direct message from one user to another
- **UserListMessage**: Server broadcasts current list of connected users
- **SystemMessage**: Notifications about users joining/leaving
- **ConnectionMessage**: Connection/disconnection requests

### Server Package

#### ChatServer
- Main server application
- Listens for incoming client connections on port 5000
- Manages UserRegistry
- Broadcasts user list updates
- Thread pool pattern: Each client gets its own handler thread

#### ClientHandler
- Handles communication with a single connected client
- Implements Runnable for multi-threading
- Manages input/output streams for the client
- Forwards messages to intended recipients

#### UserRegistry
- Manages the list of currently connected users
- Thread-safe operations using CopyOnWriteArrayList
- Methods to register/unregister users
- Maintains ConnectedUser objects with handler references
- Inner class ConnectedUser: Encapsulates user information

### Client Package

#### ChatClient
- Entry point for the client application
- Prompts user for username
- Prompts for server host (defaults to localhost)
- Launches ChatClientGUI

#### ChatClientGUI
- Main user interface using Swing
- Components:
  - User list (left side) - displays connected users
  - Chat area (center) - shows conversation history
  - Message input field (bottom) - for typing messages
  - Status label - shows connection status
- Implements MessageListener interface for receiving messages
- Handles user interactions and message display
- Color-coded status (Red=disconnected, Green=connected)

#### ChatController
- Manages communication between GUI and network layer
- Encapsulates ChatClientConnection
- Provides simplified methods for sending messages
- Demonstrates single responsibility principle

#### ClientConnection
- Manages socket communication with server
- Implements Runnable for receiving messages in separate thread
- Implements Observer pattern with MessageListener interface
- Handles serialization/deserialization of Message objects
- Manages connection lifecycle

## How to Run

### Prerequisites
- Java Development Kit (JDK) 8 or higher
- Windows OS (for .bat scripts) or Linux/Mac with bash

### Build

#### Windows:
```bash
cd e:\Chat-application
build.bat
```

#### Linux/Mac:
```bash
cd Chat-application
javac -d bin src/chat/common/*.java src/chat/server/*.java src/chat/client/*.java
```

### Run Server

#### Windows:
```bash
run_server.bat
```

Expected output:
```
[SERVER] Chat Server started on port 5000
[SERVER] New connection attempt from: 127.0.0.1
[SERVER] User connected: Alice
[SERVER] New connection attempt from: 127.0.0.1
[SERVER] User connected: Bob
```

#### Linux/Mac:
```bash
java -cp bin chat.server.ChatServer
```

### Run Client(s)

#### Windows:
```bash
run_client.bat
```

#### Linux/Mac:
```bash
java -cp bin chat.client.ChatClient
```

For multiple clients, open multiple terminal windows and run the client command in each.

## Usage

1. **Start the Server**:
   - Run `run_server.bat` or equivalent command
   - Server will start listening on port 5000

2. **Start Client(s)**:
   - Run `run_client.bat` or equivalent command
   - Enter your name when prompted
   - Enter server host (default: localhost)
   - GUI window will appear

3. **Send Messages**:
   - User list appears on the left side
   - Click on a user to start chatting
   - Type message in the input field
   - Press Send button or Enter key
   - Message history appears in the chat area

4. **Disconnect**:
   - Close the client window
   - Client will automatically notify server and unregister

## Message Flow

1. Client connects and sends ConnectionMessage(connect=true)
2. Server receives connection and registers user
3. Server broadcasts UserListMessage to all clients
4. Client selects user from list
5. Client sends ChatMessage to server
6. Server forwards ChatMessage to recipient
7. Recipient receives and displays ChatMessage
8. On disconnect, server broadcasts updated UserListMessage

## Thread Safety

- **UserRegistry**: Uses CopyOnWriteArrayList for thread-safe user list operations
- **ClientHandler**: Synchronizes output stream access
- **ClientConnection**: Uses volatile flags for thread-safe state management
- **ChatServer**: Uses synchronized methods for user management

## Error Handling

- Connection failures are caught and logged
- Graceful disconnection on network errors
- Invalid recipients are detected and reported
- Message serialization errors are handled
- Server continues running if a client connection fails

## Limitations

- No persistent storage (messages lost when server stops)
- No encryption (messages sent in plain text)
- No group messaging (only direct user-to-user)
- No message history beyond current session
- Limited to local network communication

## Future Enhancements

- Add message persistence with database
- Implement group messaging
- Add message encryption
- Implement user authentication
- Add file transfer capability
- Add message search and history
- Implement typing indicators
- Add user status (online/away/busy)
- Create mobile client

## Code Quality

- Clean separation of concerns (Server, Client, Communication layers)
- Comprehensive documentation and comments
- Consistent naming conventions
- Error handling and logging
- Thread-safe operations
- Follows Java coding standards

## Testing

To test the application:

1. Start the server
2. Open 2-3 client windows
3. Each client selects a different user
4. Send messages between clients
5. Watch user list update when clients connect/disconnect
6. Close clients and verify server handles disconnections

## License

This project is provided as an educational example for learning Java OOP concepts and socket programming.
