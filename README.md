# LAN Notice & Notification System

A multithreaded, desktop-based local area network (LAN) communication and notice notification system built using **Java**, **Swing (GUI)**, and **TCP Socket Programming**.

## 🚀 Features
- **Real-time Multi-client Connection:** Built with a multithreaded server architecture (`ServerSocket` and `ClientHandler`) allowing multiple users to connect simultaneously without UI lagging.
- **Dynamic User List Synchronization:** Automatically tracks online users and updates the GUI list in real-time when clients join or disconnect.
- **Broadcast & Private Messaging:** Supports both public broadcast messages (`ALL`) and secure 1-on-1 private messaging between connected LAN clients.
- **Timestamped Logs:** Every message and server notification is marked with a precise timestamp.

## 🛠️ Tech Stack
- **Language:** Java (JDK 21)
- **GUI Framework:** Java Swing / AWT
- **Networking:** Java Sockets (TCP/IP)
- **Concurrency:** Multithreading (`Runnable`, `Thread`), Thread-safe Collections (`Collections.synchronizedSet`)

## 📂 Project Structure
LAN-Notice-System/
│
├── src/
│   ├── common/
│   │   └── Message.java        # Object model for communication (Broadcast/Private/UserList)
│   ├── server/
│   │   └── Server.java         # Multithreaded TCP Server & ClientHandler logic
│   └── client/
│       └── Client.java         # Swing GUI Client with Asynchronous Message Reader
└── bin/                        # Compiled class files output directory

## ⚙️ How to Compile and Run

### 1. Compile the Source Code
Open your terminal in the project root directory and run:
```bash
javac -d bin src/common/Message.java src/server/Server.java src/client/Client.java