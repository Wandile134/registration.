package registration;

import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class MessageManager {

    // ── Five Arrays ───────────────────────────────────────────────
    private ArrayList<Message> sentMessages        = new ArrayList<>();
    private ArrayList<Message> disregardedMessages = new ArrayList<>();
    private ArrayList<Message> storedMessages      = new ArrayList<>();
    private ArrayList<String>  messageHashes       = new ArrayList<>();
    private ArrayList<String>  messageIDs          = new ArrayList<>();

    private int totalSent  = 0;
    private boolean saveToFile = true;

    // Normal constructor - loads from JSON on startup
    public MessageManager() {
        this.saveToFile = true;
        loadMessagesFromJSON();
    }

    // Test constructor - skips file operations
    public MessageManager(boolean saveToFile) {
        this.saveToFile = saveToFile;
    }

    // ── Load from JSON ────────────────────────────────────────────
    public void loadMessagesFromJSON() {
        try {
            // Check if file exists first
            if (!Files.exists(Paths.get("messages.json"))) {
                System.out.println("No previous messages found.");
                return;
            }

            // Read the file content
            String content = new String(Files.readAllBytes(Paths.get("messages.json")));
            JSONArray jsonArray = new JSONArray(content);

            // Loop through each message in the file
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                String id     = obj.getString("messageID");
                String hash   = obj.getString("messageHash");
                String recip  = obj.getString("recipient");
                String text   = obj.getString("message");
                String status = obj.getString("status");

                // Recreate message from saved data
                Message msg = new Message(i + 1, recip, text);

                if (status.equals("sent")) {
                    sentMessages.add(msg);
                    messageHashes.add(msg.getMessageHash());
                    messageIDs.add(msg.getMessageID());
                    totalSent++;
                } else if (status.equals("stored")) {
                    storedMessages.add(msg);
                    messageHashes.add(msg.getMessageHash());
                    messageIDs.add(msg.getMessageID());
                }
            }

            System.out.println("Messages loaded from messages.json");

        } catch (IOException e) {
            System.out.println("Could not load messages: " + e.getMessage());
        }
    }

    // ── Compose ───────────────────────────────────────────────────
    public Message composeMessage(int messageNumber, String recipient, String text) {
        if (!Message.isValidRecipient(recipient)) {
            System.out.println("Cell phone number is incorrectly formatted or does " +
                    "not contain an international code. Please correct " +
                    "the number and try again.");
            return null;
        }
        if (!Message.isValidMessage(text)) {
            int over = text.trim().length() - 250;
            System.out.println("Message exceeds 250 characters by " + over +
                    "; please reduce the size.");
            return null;
        }
        System.out.println("Message ready to send.");
        return new Message(messageNumber, recipient, text);
    }

    // ── Send ──────────────────────────────────────────────────────
    public void sendMessage(Message msg) {
        sentMessages.add(msg);
        messageHashes.add(msg.getMessageHash());
        messageIDs.add(msg.getMessageID());
        totalSent++;
        System.out.println("Message successfully sent.");
        msg.printDetails();
        if (saveToFile) saveMessagesToJSON();
    }

    // ── Disregard ─────────────────────────────────────────────────
    public void disregardMessage(Message msg) {
        disregardedMessages.add(msg);
        System.out.println("Press 0 to delete the message.");
    }

    public void disregardMessage() {
        System.out.println("Press 0 to delete the message.");
    }

    // ── Store ─────────────────────────────────────────────────────
    public void storeMessage(Message msg) {
        storedMessages.add(msg);
        messageHashes.add(msg.getMessageHash());
        messageIDs.add(msg.getMessageID());
        System.out.println("Message successfully stored.");
        if (saveToFile) saveMessagesToJSON();
    }

    // ── Option 2 ──────────────────────────────────────────────────
    public void showRecentMessages() {
        System.out.println("Coming Soon.");
    }

    // ── Option 4a: Display all stored ────────────────────────────
    public void displayStoredMessages() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        System.out.println("=== Stored Messages ===");
        for (Message msg : storedMessages) {
            System.out.println("Recipient : " + msg.getRecipient());
            System.out.println("Message   : " + msg.getMessageText());
            System.out.println("---");
        }
    }

    // ── Option 4b: Longest stored message ────────────────────────
    public void displayLongestMessage() {
        if (storedMessages.isEmpty()) {
            System.out.println("No stored messages.");
            return;
        }
        Message longest = storedMessages.get(0);
        for (Message msg : storedMessages) {
            if (msg.getMessageText().length() > longest.getMessageText().length()) {
                longest = msg;
            }
        }
        System.out.println("=== Longest Stored Message ===");
        longest.printDetails();
    }

    // ── Option 4c: Search by Message ID ──────────────────────────
    public void searchByMessageID(String id) {
        boolean found = false;
        for (Message msg : storedMessages) {
            if (msg.getMessageID().equals(id)) {
                System.out.println("Recipient : " + msg.getRecipient());
                System.out.println("Message   : " + msg.getMessageText());
                found = true;
            }
        }
        if (!found) System.out.println("No message found with ID: " + id);
    }

    // ── Option 4d: Search by recipient ───────────────────────────
    public void searchByRecipient(String recipient) {
        boolean found = false;
        for (Message msg : storedMessages) {
            if (msg.getRecipient().equals(recipient)) {
                msg.printDetails();
                found = true;
            }
        }
        if (!found) System.out.println("No messages found for: " + recipient);
    }

    // ── Option 4e: Delete by hash ─────────────────────────────────
    public void deleteByHash(String hash) {
        boolean found = false;
        for (int i = 0; i < storedMessages.size(); i++) {
            if (storedMessages.get(i).getMessageHash().equals(hash.toUpperCase())) {
                storedMessages.remove(i);
                messageHashes.remove(hash.toUpperCase());
                System.out.println("Message deleted successfully.");
                found = true;
                if (saveToFile) saveMessagesToJSON();
                break;
            }
        }
        if (!found) System.out.println("No message found with hash: " + hash);
    }

    // ── Option 4f: Full report ────────────────────────────────────
    public void displayFullReport() {
        System.out.println("=== Full Report ===");
        System.out.println("--- Sent Messages ---");
        for (Message msg : sentMessages) msg.printDetails();
        System.out.println("--- Stored Messages ---");
        for (Message msg : storedMessages) msg.printDetails();
        System.out.println("--- Disregarded Messages ---");
        for (Message msg : disregardedMessages) msg.printDetails();
        System.out.println("Total sent: " + totalSent);
    }

    // ── Save to JSON ──────────────────────────────────────────────
    private void saveMessagesToJSON() {
        JSONArray jsonArray = new JSONArray();
        for (Message msg : sentMessages) {
            JSONObject obj = new JSONObject();
            obj.put("messageID",   msg.getMessageID());
            obj.put("messageHash", msg.getMessageHash());
            obj.put("recipient",   msg.getRecipient());
            obj.put("message",     msg.getMessageText());
            obj.put("status",      "sent");
            jsonArray.put(obj);
        }
        for (Message msg : storedMessages) {
            JSONObject obj = new JSONObject();
            obj.put("messageID",   msg.getMessageID());
            obj.put("messageHash", msg.getMessageHash());
            obj.put("recipient",   msg.getRecipient());
            obj.put("message",     msg.getMessageText());
            obj.put("status",      "stored");
            jsonArray.put(obj);
        }
        try (FileWriter file = new FileWriter("messages.json")) {
            file.write(jsonArray.toString(4));
            System.out.println("Messages saved to messages.json");
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    // ── Total ─────────────────────────────────────────────────────
    public void printTotalSent() {
        System.out.println("============================================");
        System.out.println("Total messages sent: " + totalSent);
        System.out.println("============================================");
    }

    public int getTotalSent()                        { return totalSent; }
    public ArrayList<Message> getSentMessages()      { return sentMessages; }
    public ArrayList<Message> getStoredMessages()    { return storedMessages; }
    public ArrayList<String>  getMessageHashes()     { return messageHashes; }
    public ArrayList<String>  getMessageIDs()        { return messageIDs; }
}