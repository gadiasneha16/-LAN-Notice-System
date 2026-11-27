package client;

import common.Message;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class Client {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;

    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JLabel statusLabel;
    
    private DefaultListModel<String> userListModel;
    private JList<String> userListUI;
    private JComboBox<String> recipientComboBox;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Client().showLoginDialog());
    }

    private void showLoginDialog() {
        String inputName = JOptionPane.showInputDialog(null, "Enter your name/ID for LAN Notice System:", "LAN Client Login", JOptionPane.QUESTION_MESSAGE);
        if (inputName == null || inputName.trim().isEmpty()) {
            System.exit(0);
        }
        this.username = inputName.trim();
        initializeGUI();
        connectToServer();
    }

    private void initializeGUI() {
        frame = new JFrame("LAN Notice System - Client: " + username);
        frame.setSize(650, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(chatArea);

        statusLabel = new JLabel("Status: Connecting to Server...", JLabel.CENTER);
        statusLabel.setForeground(Color.RED);

        userListModel = new DefaultListModel<>();
        userListUI = new JList<>(userListModel);
        JScrollPane userScrollPane = new JScrollPane(userListUI);
        userScrollPane.setBorder(BorderFactory.createTitledBorder("Online Users"));
        userScrollPane.setPreferredSize(new Dimension(150, 0));

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        
        recipientComboBox = new JComboBox<>();
        recipientComboBox.addItem("ALL (Broadcast)");
        
        messageField = new JTextField();
        sendButton = new JButton("Send");
        sendButton.setEnabled(false);

        JPanel inputSubPanel = new JPanel(new BorderLayout(5, 5));
        inputSubPanel.add(recipientComboBox, BorderLayout.WEST);
        inputSubPanel.add(messageField, BorderLayout.CENTER);

        bottomPanel.add(inputSubPanel, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(userScrollPane, BorderLayout.EAST);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        ActionListener sendAction = e -> sendMessage();
        sendButton.addActionListener(sendAction);
        messageField.addActionListener(sendAction);

        frame.setVisible(true);
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12346); // Connected to Port 12346
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            Message loginMsg = new Message(username, "ALL", username + " connected.", "LOGIN", getTime());
            out.writeObject(loginMsg);
            out.flush();

            statusLabel.setText("Status: Connected (Online)");
            statusLabel.setForeground(new java.awt.Color(0, 128, 0));
            sendButton.setEnabled(true);

            new Thread(new IncomingReader()).start();

        } catch (IOException e) {
            statusLabel.setText("Status: Connection Failed!");
            JOptionPane.showMessageDialog(frame, "Could not connect to server at localhost:12346\nMake sure Server is running!", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendMessage() {
        String content = messageField.getText().trim();
        if (content.isEmpty()) return;

        try {
            String time = getTime();
            String selectedRecipient = (String) recipientComboBox.getSelectedItem();
            
            String recipient = "ALL";
            String type = "BROADCAST";

            if (selectedRecipient != null && !selectedRecipient.startsWith("ALL")) {
                recipient = selectedRecipient;
                type = "PRIVATE";
            }

            Message msg = new Message(username, recipient, content, type, time);
            out.writeObject(msg);
            out.flush();

            if ("PRIVATE".equals(type)) {
                chatArea.append("[" + time + "] (Private to " + recipient + "): " + content + "\n");
            } else {
                chatArea.append("[" + time + "] Me: " + content + "\n");
            }
            
            messageField.setText("");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error sending message to server.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    private class IncomingReader implements Runnable {
        @Override
        public void run() {
            try {
                Message msg;
                while ((msg = (Message) in.readObject()) != null) {
                    final Message finalMsg = msg;
                    SwingUtilities.invokeLater(() -> {
                        if ("USER_LIST".equals(finalMsg.getType())) {
                            List<String> users = finalMsg.getUserList();
                            if (users != null) {
                                userListModel.clear();
                                
                                String currentSelected = (String) recipientComboBox.getSelectedItem();
                                recipientComboBox.removeAllItems();
                                recipientComboBox.addItem("ALL (Broadcast)");

                                for (String user : users) {
                                    if (!user.equals(username)) {
                                        recipientComboBox.addItem(user);
                                    }
                                    userListModel.addElement(user);
                                }

                                if (currentSelected != null) {
                                    recipientComboBox.setSelectedItem(currentSelected);
                                }
                            }
                        } else if ("PRIVATE".equals(finalMsg.getType())) {
                            chatArea.append("[" + finalMsg.getTimestamp() + "] [PRIVATE from " + finalMsg.getSender() + "]: " + finalMsg.getContent() + "\n");
                        } else {
                            chatArea.append("[" + finalMsg.getTimestamp() + "] " + finalMsg.getSender() + ": " + finalMsg.getContent() + "\n");
                        }
                    });
                }
            } catch (IOException | ClassNotFoundException e) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Status: Disconnected from Server");
                    statusLabel.setForeground(Color.RED);
                    sendButton.setEnabled(false);
                    JOptionPane.showMessageDialog(frame, "Lost connection to the server.", "Disconnected", JOptionPane.WARNING_MESSAGE);
                });
            }
        }
    }
}