package common;

import java.io.Serializable;
import java.util.List;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sender;
    private String recipient; // "ALL" for broadcast, or specific username
    private String content;
    private String type;      // "BROADCAST", "PRIVATE", "LOGIN", "USER_LIST"
    private String timestamp;
    private List<String> userList; // Naya field online users list ke liye

    public Message(String sender, String recipient, String content, String type, String timestamp) {
        this.sender = sender;
        this.recipient = recipient;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public List<String> getUserList() { return userList; }
    public void setUserList(List<String> userList) { this.userList = userList; }
}