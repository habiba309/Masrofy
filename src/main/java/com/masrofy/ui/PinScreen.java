package com.masrofy.ui;

import com.masrofy.repository.DatabaseManager;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;

/**
 * PIN authentication screen — desktop centered card style.
 * @author Team Coders
 * @version 2.0
 */
public class PinScreen {

    private Stage stage;

    public PinScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        // ── Two-column layout: brand left, form right ──
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: #0d1117;");

        // ── Left panel (brand) ──
        VBox brandPanel = new VBox(20);
        brandPanel.setAlignment(Pos.CENTER);
        brandPanel.setPrefWidth(480);
        brandPanel.setMinWidth(380);
        brandPanel.setPadding(new Insets(60));
        brandPanel.setStyle("""
            -fx-background-color: #161b22;
            -fx-border-color: #21262d;
            -fx-border-width: 0 1 0 0;
        """);

        Label logoCircle = new Label("م");
        logoCircle.setFont(Font.font("Arial", FontWeight.BOLD, 52));
        logoCircle.setTextFill(Color.web(AppStyles.ACCENT_CYAN));
        logoCircle.setStyle("""
            -fx-background-color: rgba(56,139,253,0.12);
            -fx-background-radius: 24;
            -fx-padding: 14 28;
            -fx-border-color: rgba(56,139,253,0.3);
            -fx-border-radius: 24;
            -fx-border-width: 1;
        """);

        Label appName = new Label("مصروفي");
        appName.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        appName.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Label tagline = new Label("Your Personal Budget Manager");
        tagline.setFont(Font.font("Arial", 14));
        tagline.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));

        Separator sep = new Separator();
        sep.setMaxWidth(120);
        sep.setStyle("-fx-background-color: #21262d;");

        VBox features = new VBox(12);
        features.setAlignment(Pos.CENTER_LEFT);
        for (String f : new String[]{"📊  Track daily spending", "💰  Smart daily limits", "🔔  Budget alerts", "📈  Spending analytics"}) {
            Label fl = new Label(f);
            fl.setFont(Font.font("Arial", 13));
            fl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        }
        addFeature(features, "📊  Track daily spending");
        addFeature(features, "💰  Smart daily limits");
        addFeature(features, "🔔  Budget alerts");
        addFeature(features, "📈  Spending analytics");

        brandPanel.getChildren().addAll(logoCircle, appName, tagline, sep, features);

        // ── Right panel (form) ──
        VBox formPanel = new VBox(20);
        formPanel.setAlignment(Pos.CENTER);
        formPanel.setPadding(new Insets(60, 80, 60, 80));
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        Label formTitle = new Label("Welcome back");
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        formTitle.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Label formSubtitle = new Label("Enter your PIN to continue");
        formSubtitle.setFont(Font.font("Arial", 14));
        formSubtitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));

        Separator formSep = new Separator();
        formSep.setStyle("-fx-background-color: #21262d;");

        Label pinLabel = new Label("PIN");
        pinLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        pinLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        pinLabel.setMaxWidth(Double.MAX_VALUE);

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter your PIN");
        pinField.setMaxWidth(Double.MAX_VALUE);
        pinField.setStyle(AppStyles.TEXT_FIELD + "-fx-font-size: 18; -fx-alignment: center;");
        pinField.setPrefHeight(50);

        Label errorLabel = new Label("");
        errorLabel.setTextFill(Color.web(AppStyles.ACCENT_RED));
        errorLabel.setFont(Font.font("Arial", 12));
        errorLabel.setMaxWidth(Double.MAX_VALUE);

        Button loginBtn = new Button("🔓  Sign In");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(46);
        loginBtn.setStyle(AppStyles.BTN_PRIMARY + "-fx-font-size: 14;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER + "-fx-font-size: 14;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(AppStyles.BTN_PRIMARY + "-fx-font-size: 14;"));

        Separator orSep = new Separator();
        orSep.setStyle("-fx-background-color: #21262d;");

        Button setupBtn = new Button("First time? Create a PIN →");
        setupBtn.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: #388bfd;
            -fx-font-size: 13;
            -fx-cursor: hand;
            -fx-border-color: transparent;
        """);
        setupBtn.setOnMouseEntered(e -> setupBtn.setTextFill(Color.web(AppStyles.ACCENT_CYAN)));
        setupBtn.setOnMouseExited(e -> setupBtn.setTextFill(Color.web(AppStyles.ACCENT_BLUE)));
        setupBtn.setOnAction(e -> showSetupPinDialog());

        loginBtn.setOnAction(e -> handleLogin(pinField.getText(), errorLabel));
        pinField.setOnAction(e -> loginBtn.fire());

        formPanel.getChildren().addAll(
                formTitle, formSubtitle, formSep,
                pinLabel, pinField, errorLabel,
                loginBtn, orSep, setupBtn
        );

        root.getChildren().addAll(brandPanel, formPanel);

        // Fade in
        root.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(600), root);
        ft.setFromValue(0); ft.setToValue(1); ft.play();

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — Login");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.show();
    }

    private void addFeature(VBox container, String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", 13));
        lbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        container.getChildren().add(lbl);
    }

    private void handleLogin(String pin, Label errorLabel) {
        if (pin.isEmpty()) {
            shakeError(errorLabel, "Please enter your PIN.");
            return;
        }
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM users LIMIT 1");
            if (!rs.next()) {
                shakeError(errorLabel, "No PIN set. Click 'Create a PIN' below.");
                return;
            }
            String savedPin = rs.getString("pin");
            rs.close();
            if (pin.equals(savedPin)) {
                goToNextScreen();
            } else {
                shakeError(errorLabel, "❌ Incorrect PIN. Try again.");
            }
        } catch (SQLException e) {
            errorLabel.setText("Error: " + e.getMessage());
        }
    }

    private void shakeError(Label label, String message) {
        label.setText(message);
        TranslateTransition shake = new TranslateTransition(Duration.millis(60), label);
        shake.setFromX(-8); shake.setToX(8);
        shake.setCycleCount(4); shake.setAutoReverse(true);
        shake.play();
    }

    private void showSetupPinDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Create PIN");
        dialog.initOwner(stage);

        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle(AppStyles.ROOT_BG);
        root.setMaxWidth(380);

        Label title = new Label("🔐  Create Your PIN");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.ACCENT_CYAN));

        Label newLbl = new Label("New PIN (min 4 digits)");
        newLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        newLbl.setFont(Font.font("Arial", 12));

        PasswordField newPin = new PasswordField();
        newPin.setPromptText("New PIN");
        newPin.setStyle(AppStyles.TEXT_FIELD);

        Label confLbl = new Label("Confirm PIN");
        confLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        confLbl.setFont(Font.font("Arial", 12));

        PasswordField confirmPin = new PasswordField();
        confirmPin.setPromptText("Confirm PIN");
        confirmPin.setStyle(AppStyles.TEXT_FIELD);

        Label errLabel = new Label("");
        errLabel.setTextFill(Color.web(AppStyles.ACCENT_RED));

        Button saveBtn = new Button("💾  Save PIN");
        saveBtn.setStyle(AppStyles.BTN_PRIMARY);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(44);
        saveBtn.setOnMouseEntered(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        saveBtn.setOnMouseExited(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY));
        saveBtn.setOnAction(e -> {
            String p = newPin.getText(), c = confirmPin.getText();
            if (p.length() < 4) { errLabel.setText("PIN must be at least 4 digits!"); return; }
            if (!p.equals(c)) { errLabel.setText("PINs do not match!"); return; }
            savePin(p);
            dialog.close();
        });

        root.getChildren().addAll(title, newLbl, newPin, confLbl, confirmPin, errLabel, saveBtn);

        Scene scene = new Scene(root, 380, 380);
        scene.setFill(Color.web(AppStyles.BG_PRIMARY));
        dialog.setScene(scene);
        dialog.show();
    }

    private void savePin(String pin) {
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            conn.createStatement().execute("DELETE FROM users");
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (userId,name,email,pin) VALUES (?,?,?,?)");
            ps.setString(1, java.util.UUID.randomUUID().toString());
            ps.setString(2, "User");
            ps.setString(3, "");
            ps.setString(4, pin);
            ps.executeUpdate(); ps.close();
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setContentText("✅ PIN saved! You can now sign in.");
            a.showAndWait();
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void goToNextScreen() {
        com.masrofy.service.BudgetService service = new com.masrofy.service.BudgetService();
        if (service.getLatestCycle() == null) {
            new BudgetSetupScreen(stage).show();
        } else {
            new DashboardScreen(stage).show();
        }
    }
}