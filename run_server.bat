@echo off
REM Run server script for Chat Application

echo Starting Chat Server...
echo Server will listen on port 5000

java -cp bin chat.server.ChatServer
