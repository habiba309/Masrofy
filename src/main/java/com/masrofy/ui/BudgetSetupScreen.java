package com.masrofy.ui;

import com.masrofy.service.BudgetService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Budget setup screen for creating a new budget cycle.
 * Shown when no active cycle exists.
 * @author Team Coders
 * @version 1.0
 */
public class BudgetSetupScreen {

    private Stage stage;
    private BudgetService budgetService;

    /**
     * Constructor.
     * @param stage the main application stage
     */
    public BudgetSetupScreen(Stage stage) {
        this.stage = stage;
        this.budgetService = new BudgetService();
    }

    /**
     * Displays the budget setup screen.
     */
    public void show() {
        // ── Root Layout ──
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #0d1117;");

        // ── Title ──
        Label title = new Label("Setup Your Budget");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#79c0ff"));

        Label subtitle = new Label("Set your monthly allowance");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#8b949e"));

        // ── Amount Field ──
        Label amountLabel = new Label("Total Allowance (EGP)");
        amountLabel.setTextFill(Color.WHITE);
        amountLabel.setFont(Font.font("Arial", 14));

        TextField amountField = new TextField();
        amountField.setPromptText("e.g. 5000");
        amountField.setMaxWidth(300);
        amountField.setStyle("""
            -fx-background-color: #161b22;
            -fx-text-fill: white;
            -fx-border-color: #30363d;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10;
            -fx-font-size: 14;
        """);

        // ── Start Date ──
        Label startLabel = new Label("Start Date");
        startLabel.setTextFill(Color.WHITE);
        startLabel.setFont(Font.font("Arial", 14));

        DatePicker startPicker = new DatePicker(LocalDate.now());
        startPicker.setMaxWidth(300);
        startPicker.setStyle("""
            -fx-background-color: #161b22;
            -fx-border-color: #30363d;
            -fx-border-radius: 8;
        """);

        // ── End Date ──
        Label endLabel = new Label("End Date");
        endLabel.setTextFill(Color.WHITE);
        endLabel.setFont(Font.font("Arial", 14));

        DatePicker endPicker = new DatePicker(LocalDate.now().plusMonths(1));
        endPicker.setMaxWidth(300);
        endPicker.setStyle("""
            -fx-background-color: #161b22;
            -fx-border-color: #30363d;
            -fx-border-radius: 8;
        """);

        // ── Daily Limit Preview ──
        Label previewLabel = new Label("Daily Limit: ---");
        previewLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        previewLabel.setTextFill(Color.web("#3fb950"));

        // ── Update preview when amount changes ──
        amountField.textProperty().addListener((obs, old, newVal) -> {
            updatePreview(newVal, startPicker, endPicker, previewLabel);
        });
        startPicker.valueProperty().addListener((obs, old, newVal) -> {
            updatePreview(amountField.getText(), startPicker, endPicker, previewLabel);
        });
        endPicker.valueProperty().addListener((obs, old, newVal) -> {
            updatePreview(amountField.getText(), startPicker, endPicker, previewLabel);
        });

        // ── Error Label ──
        Label errorLabel = new Label("");
        errorLabel.setTextFill(Color.web("#79c0ff"));
        errorLabel.setFont(Font.font("Arial", 12));

        // ── Start Button ──
        Button startBtn = new Button("Start Budget! 🚀");
        startBtn.setStyle("""
            -fx-background-color: #238636;
            -fx-text-fill: white;
            -fx-font-size: 16;
            -fx-padding: 12 40;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);
        startBtn.setPrefWidth(300);

        // ── Action ──
        startBtn.setOnAction(e -> {
            handleSetup(amountField, startPicker, endPicker, errorLabel);
        });

        // ── Add to root ──
        root.getChildren().addAll(
                title, subtitle,
                new Separator(),
                amountLabel, amountField,
                startLabel, startPicker,
                endLabel, endPicker,
                previewLabel,
                errorLabel,
                startBtn
        );

        // ── Scene ──
        Scene scene = new Scene(root);
        stage.setMaximized(false);
        stage.setMaximized(true);
        stage.setTitle("Masrofy - Budget Setup");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Updates the daily limit preview label.
     */
    private void updatePreview(String amountText, DatePicker start,
                               DatePicker end, Label preview) {
        try {
            double amount = Double.parseDouble(amountText);
            LocalDate startDate = start.getValue();
            LocalDate endDate = end.getValue();

            if (startDate != null && endDate != null
                    && endDate.isAfter(startDate) && amount > 0) {
                long days = java.time.temporal.ChronoUnit.DAYS
                        .between(startDate, endDate) + 1;
                double daily = amount / days;
                preview.setText(String.format(
                        "Daily Limit: %.2f EGP (over %d days)", daily, days));
            }
        } catch (NumberFormatException ex) {
            preview.setText("Daily Limit: ---");
        }
    }

    /**
     * Handles budget setup form submission.
     */
    private void handleSetup(TextField amountField, DatePicker startPicker,
                             DatePicker endPicker, Label errorLabel) {
        // Validate amount
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            errorLabel.setText("Please enter your allowance amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            errorLabel.setText("Please enter a valid number.");
            return;
        }

        // Validate dates
        LocalDate startDate = startPicker.getValue();
        LocalDate endDate = endPicker.getValue();

        if (startDate == null || endDate == null) {
            errorLabel.setText("Please select start and end dates.");
            return;
        }

        if (endDate.isBefore(startDate)) {
            errorLabel.setText("End date must be after start date.");
            return;
        }

        // Create budget cycle
        try {
            budgetService.createBudgetCycle(amount, startDate, endDate);
            // Navigate to Dashboard
            new DashboardScreen(stage).show();
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}