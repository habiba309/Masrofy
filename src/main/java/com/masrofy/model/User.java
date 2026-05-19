package com.masrofy.model;

/**
 * Represents the application user.
 * Stores basic identity data and security PIN.
 * @author Team Coders
 * @version 1.0
 */
public class User {

    private String userId;
    private String pin;
    private String email;
    private String name;
    

    /**
     * Constructor to create a new User.
     * @param userId unique identifier
     * @param name user's full name
     * @param email user's email
     * @param pin security PIN
     */
    public User(String userId, String name, String email, String pin) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.pin = pin;
    }

    // Getters
    
    public String getName() { return name; }
    public String getPin() { return pin; }
    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    

    // Setters
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPin(String pin) { this.pin = pin; }

    /**
     * Updates the user's profile information.
     * Referenced in SDS Class Diagram.
     * @param name new name
     * @param email new email
     */
    public void updateProfile(String newname, String newemail) {
        if (newname != null && !newname.trim().isEmpty()) {
            this.name = newname.trim();
        }
        if (newemail != null && !newemail.trim().isEmpty()) {
            this.email = newemail.trim();
        }
    }

    /**
     * Returns a summary of user data for Dashboard display.
     * Referenced in SDS Sequence Diagram (US#1).
     * @return formatted summary string
     */
    public String getSummary() {
        return "User: " + name + " | Email: " + email;
    }

    @Override
    public String toString() {
        return "User{name=" + name + ", email=" + email + "}";
    }
}