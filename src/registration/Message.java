package registration;

import java.util.Random;

public class Message {

    private String messageID;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;

    // This is like filling in the envelope
    public Message(int messageNumber, String recipient, String messageText) {
        this.messageID     = generateMessageID();
        this.messageNumber = messageNumber;
        this.recipient     = recipient;
        this.messageText   = messageText;
        this.messageHash   = generateHash();
    }

    // Creates a random 10 digit ID number
    private String generateMessageID() {
        Random rand = new Random();
        long id = (long)(rand.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(id);
    }

    // Builds the hash e.g. 47:1:HI THANKS
    private String generateHash() {
        String first2 = messageID.substring(0, 2);
        String[] words = messageText.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord  = words.length > 1 ? words[words.length - 1] : words[0];
        return (first2 + ":" + messageNumber + ":" + firstWord + " " + lastWord).toUpperCase();
    }

    // Checks the recipient number is valid
    public static boolean isValidRecipient(String recipient) {
        if (recipient == null) return false;
        recipient = recipient.trim();
        return recipient.startsWith("+") && recipient.length() >= 10 
                                        && recipient.length() <= 13;
    }

    // Checks message is not too long
    public static boolean isValidMessage(String msg) {
        return msg != null && msg.trim().length() <= 250;
    }

    // These let other files READ the information
    public String getMessageID()     { return messageID; }
    public int    getMessageNumber() { return messageNumber; }
    public String getRecipient()     { return recipient; }
    public String getMessageText()   { return messageText; }
    public String getMessageHash()   { return messageHash; }

    // Prints all message details neatly
    public void printDetails() {
        System.out.println("--------------------------------------------");
        System.out.println("Message ID   : " + messageID);
        System.out.println("Message Hash : " + messageHash);
        System.out.println("Recipient    : " + recipient);
        System.out.println("Message      : " + messageText);
        System.out.println("--------------------------------------------");
    }
}