# Tic Tac Toe - Run Guide

This guide provides simple command-line instructions to run the game and the server.

## Prerequisites
- Java Development Kit (JDK) installed.

## 1. Compile the Project
Open a terminal in the project root (`TicTactoe-main`) and run:
```powershell
javac -d bin -cp "lib/*" -sourcepath src src/Main.java src/backend/networks/GameServer.java
```

## 2. Start the Server
Run this command in a terminal to start the game server:
```powershell
java -cp "bin;lib/*" backend.networks.GameServer
```

## 3. Start the App
Run this command in a new terminal to start the game application:
```powershell
java -cp "bin;lib/*" Main
```

---
*Note: To play with a friend, both need to be on the same network or use a port-forwarding service (like ngrok, which was removed per request).*
