package com.masrofy.model;

import java.time.LocalDate;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * Responsible for sending local notifications when spending thresholds are reached.
 * Triggers alerts at 80% and 100% of total allowance.
 * @author Team Coders
 * @version 1.0
 */
public class Notification {

    private String notificationId;
    private String message;
    private double thresholdPercentage;
    private LocalDate dateTriggered;

    /**
     * Constructor for Notification.
     * @param notificationId unique identifier
     * @param message notification message
     * @param thresholdPercentage percentage at which notification triggers
     * @param dateTriggered date notification was sent
     */
    public Notification(String notificationId, String message,
                        double thresholdPercentage, LocalDate dateTriggered) {
        this.notificationId = notificationId;
        this.message = message;
        this.thresholdPercentage = thresholdPercentage;
        this.dateTriggered = dateTriggered;
    }

    /**
     * Sends the notification as a JavaFX Alert dialog.
     * Uses Platform.runLater to ensure it runs on the JavaFX Application Thread.
     * Referenced in SDS Sequence Diagrams (US#2, US#6).
     */
    public void sendNotification() {
        System.out.println("NOTIFICATION: " + message);
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.WARNING);
            alert.setTitle("Budget Alert");
            alert.setHeaderText("Spending Threshold Reached");
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // Getters
    public String getNotificationId() { return notificationId; }
    public String getMessage() { return message; }
    public double getThresholdPercentage() { return thresholdPercentage; }
    public LocalDate getDateTriggered() { return dateTriggered; }

    @Override
    public String toString() {
        return "Notification{message=" + message +
                ", threshold=" + thresholdPercentage + "%}";
    }
}