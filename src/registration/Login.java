package registration;

public class Login {

    private String storedUsername;
    private String storedPassword;

    // Saves the correct username and password
    public Login(String username, String password) {
        this.storedUsername = username;
        this.storedPassword = password;
    }

    // Checks if what the user typed matches what we saved
    public boolean loginUser(String username, String password) {
        return storedUsername.equals(username) && storedPassword.equals(password);
    }

    // Returns a message telling the user if login worked or not
    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + username + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
}