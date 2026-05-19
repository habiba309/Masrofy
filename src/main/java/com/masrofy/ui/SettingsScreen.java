package com.masrofy.ui;

import com.masrofy.repository.DatabaseManager;
import com.masrofy.service.BudgetService;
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
 * Settings screen — desktop sidebar layout, no "New Budget Cycle" button.
 * @author Team Coders
 * @version 2.0
 */
public class SettingsScreen {

    // FIX #4: made fields final (warnings resolved)
    private final Stage stage;

    public SettingsScreen(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle(AppStyles.ROOT_BG);

        // ── Top Bar ──
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle(AppStyles.TOP_BAR);

        Label logo = new Label("م");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.setTextFill(Color.web(AppStyles.ACCENT_CYAN));
        logo.setStyle(
                "-fx-background-color: rgba(56,139,253,0.15);" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 4 12;"
        );

        Label title = new Label("Masrofy");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label pageTitle = new Label("⚙️  Settings");
        pageTitle.setFont(Font.font("Arial", 13));
        pageTitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        pageTitle.setStyle(
                "-fx-background-color: rgba(56,139,253,0.1);" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 4 10;"
        );

        topBar.getChildren().addAll(logo, title, spacer, pageTitle);
        root.setTop(topBar);

        // ── Sidebar ──
        root.setLeft(createSidebar());

        // ── Content ──
        VBox content = new VBox(20);
        content.setPadding(new Insets(32, 40, 32, 40));
        content.setMaxWidth(760);

        Label heading = new Label("Settings");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        heading.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Label subheading = new Label("Manage your profile, security, and data.");
        subheading.setFont(Font.font("Arial", 13));
        subheading.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #21262d;");

        VBox profileSection = createSection("👤  Profile", "Update your name and email.");
        Button editProfileBtn = new Button("✏️  Edit Profile");
        editProfileBtn.setStyle(AppStyles.BTN_PRIMARY);
        editProfileBtn.setPrefHeight(40);
        editProfileBtn.setOnMouseEntered(e -> editProfileBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        editProfileBtn.setOnMouseExited(e -> editProfileBtn.setStyle(AppStyles.BTN_PRIMARY));
        editProfileBtn.setOnAction(e -> showEditProfileDialog());
        profileSection.getChildren().add(editProfileBtn);

        VBox pinSection = createSection("🔐  PIN Lock", "Change your security PIN.");
        Button changePinBtn = new Button("🔑  Change PIN");
        changePinBtn.setStyle(AppStyles.BTN_PRIMARY);
        changePinBtn.setPrefHeight(40);
        changePinBtn.setOnMouseEntered(e -> changePinBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        changePinBtn.setOnMouseExited(e -> changePinBtn.setStyle(AppStyles.BTN_PRIMARY));
        changePinBtn.setOnAction(e -> showChangePinDialog());
        pinSection.getChildren().add(changePinBtn);

        VBox resetSection = createSection(
                "⚠️  Reset Everything",
                "Clear ALL data including history and start fresh. This action cannot be undone!");
        Button resetBtn = new Button("⚠️  Reset Current Cycle");
        resetBtn.setStyle(AppStyles.BTN_DANGER);
        resetBtn.setPrefHeight(40);
        resetBtn.setOnMouseEntered(e -> resetBtn.setStyle(AppStyles.BTN_DANGER +
                "-fx-effect: dropshadow(gaussian, rgba(248,81,73,0.4), 8, 0, 0, 2);"));
        resetBtn.setOnMouseExited(e -> resetBtn.setStyle(AppStyles.BTN_DANGER));
        resetBtn.setOnAction(e -> showResetConfirmation());
        resetSection.getChildren().add(resetBtn);

        VBox aboutSection = createSection(
                "ℹ️  About Masrofy",
                "Version 1.0  •  Personal Budget Manager\nMade with ❤️ by Team Coders — CS251");

        content.getChildren().addAll(heading, subheading, sep,
                profileSection, pinSection, resetSection, aboutSection);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(AppStyles.SCROLL);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scroll);

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — Settings");
        stage.setScene(scene);
        stage.setWidth(javafx.stage.Screen.getPrimary().getVisualBounds().getWidth());
        stage.setHeight(javafx.stage.Screen.getPrimary().getVisualBounds().getHeight());
        stage.setMaximized(true);
        stage.show();
    }

    private VBox createSection(String title, String subtitle) {
        VBox section = new VBox(12);
        section.setPadding(new Insets(22));
        section.setStyle(AppStyles.CARD);

        Label titleLbl = new Label(title);
        titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        titleLbl.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Label subtitleLbl = new Label(subtitle);
        subtitleLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        subtitleLbl.setFont(Font.font("Arial", 12));
        subtitleLbl.setWrapText(true);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #21262d;");

        section.getChildren().addAll(titleLbl, subtitleLbl, sep);
        return section;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle(
                "-fx-background-color: #010409;" +
                        "-fx-border-color: #21262d;" +
                        "-fx-border-width: 0 1 0 0;" +
                        "-fx-min-width: 200;" +
                        "-fx-pref-width: 200;" +
                        "-fx-max-width: 200;"
        );

        Label sectionLabel = new Label("NAVIGATION");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        sectionLabel.setTextFill(Color.web(AppStyles.TEXT_MUTED));
        sectionLabel.setPadding(new Insets(0, 0, 8, 10));

        Button homeBtn   = createSidebarBtn("🏠  Dashboard",  false);
        Button addBtn    = createSidebarBtn("➕  Add Expense", false);
        Button histBtn   = createSidebarBtn("📋  History",    false);
        Button analytBtn = createSidebarBtn("📊  Analytics",  false);
        Button settBtn   = createSidebarBtn("⚙️  Settings",   true);

        homeBtn.setOnAction(e   -> new DashboardScreen(stage).show());
        addBtn.setOnAction(e    -> new ExpenseEntryScreen(stage).show());
        histBtn.setOnAction(e   -> new TransactionHistoryScreen(stage).show());
        analytBtn.setOnAction(e -> new AnalyticsScreen(stage).show());

        Region spring = new Region();
        VBox.setVgrow(spring, Priority.ALWAYS);

        Label versionLbl = new Label("v1.0  •  Team Coders");
        versionLbl.setFont(Font.font("Arial", 10));
        versionLbl.setTextFill(Color.web(AppStyles.TEXT_MUTED));
        versionLbl.setPadding(new Insets(0, 0, 0, 10));

        sidebar.getChildren().addAll(sectionLabel, homeBtn, addBtn, histBtn, analytBtn, settBtn, spring, versionLbl);
        return sidebar;
    }

    private Button createSidebarBtn(String text, boolean active) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);

        String activeStyle =
                "-fx-background-color: rgba(56,139,253,0.1);" +
                        "-fx-text-fill: #79c0ff;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-border-color: transparent;";

        String inactiveStyle =
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #8b949e;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-border-color: transparent;";

        String hoverStyle =
                "-fx-background-color: rgba(56,139,253,0.06);" +
                        "-fx-text-fill: #e6edf3;" +
                        "-fx-font-size: 13;" +
                        "-fx-padding: 10 18;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-border-color: transparent;";

        btn.setStyle(active ? activeStyle : inactiveStyle);

        if (!active) {
            btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
            btn.setOnMouseExited(e -> btn.setStyle(inactiveStyle));
        }
        return btn;
    }

    private void showEditProfileDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Edit Profile");
        dialog.initOwner(stage);

        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(36));
        root.setStyle(AppStyles.ROOT_BG);

        Label title = new Label("👤  Edit Profile");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.ACCENT_CYAN));

        Label nameLbl = new Label("Name");
        nameLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        nameLbl.setFont(Font.font("Arial", 12));

        TextField nameField = new TextField();
        nameField.setPromptText("Your name");
        nameField.setStyle(AppStyles.TEXT_FIELD);

        Label emailLbl = new Label("Email");
        emailLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        emailLbl.setFont(Font.font("Arial", 12));

        TextField emailField = new TextField();
        emailField.setPromptText("Your email");
        emailField.setStyle(AppStyles.TEXT_FIELD);

        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            ResultSet rs = conn.createStatement().executeQuery("SELECT name, email FROM users LIMIT 1");
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                emailField.setText(rs.getString("email"));
            }
        } catch (SQLException ex) {
            System.out.println("Error loading profile: " + ex.getMessage());
        }

        Label errLabel = new Label("");
        errLabel.setTextFill(Color.web(AppStyles.ACCENT_RED));
        errLabel.setFont(Font.font("Arial", 12));

        Button saveBtn = new Button("💾  Save Profile");
        saveBtn.setStyle(AppStyles.BTN_PRIMARY);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(44);
        saveBtn.setOnMouseEntered(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        saveBtn.setOnMouseExited(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY));
        saveBtn.setOnAction(e -> {
            try {
                Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement("UPDATE users SET name=?, email=?");
                ps.setString(1, nameField.getText().trim());
                ps.setString(2, emailField.getText().trim());
                ps.executeUpdate();
                ps.close();
                dialog.close();
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setContentText("✅ Profile updated!");
                a.showAndWait();
            } catch (SQLException ex) {
                errLabel.setText("Error: " + ex.getMessage());
            }
        });

        root.getChildren().addAll(title, nameLbl, nameField, emailLbl, emailField, errLabel, saveBtn);

        Scene scene = new Scene(root, 380, 380);
        scene.setFill(Color.web(AppStyles.BG_PRIMARY));
        dialog.setScene(scene);
        dialog.show();
    }

    private void showResetConfirmation() {
        Stage dialog = new Stage();
        dialog.setTitle("Confirm Reset");
        dialog.initOwner(stage);

        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle(AppStyles.ROOT_BG);

        Label icon = new Label("⚠️");
        icon.setFont(Font.font(40));

        Label title = new Label("Reset Everything?");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.ACCENT_RED));

        Label msg = new Label("This will delete ALL your transactions\nand budget data.\n\nThis action cannot be undone!");
        msg.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        msg.setFont(Font.font("Arial", 13));
        msg.setWrapText(true);
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(AppStyles.BTN_PRIMARY);
        cancelBtn.setPrefWidth(130);
        cancelBtn.setOnMouseEntered(e -> cancelBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        cancelBtn.setOnMouseExited(e -> cancelBtn.setStyle(AppStyles.BTN_PRIMARY));
        cancelBtn.setOnAction(e -> dialog.close());

        Button confirmBtn = new Button("⚠️  Yes, Reset");
        confirmBtn.setStyle(AppStyles.BTN_DANGER);
        confirmBtn.setPrefWidth(130);
        confirmBtn.setOnAction(e -> { resetAllData(); dialog.close(); });

        buttons.getChildren().addAll(cancelBtn, confirmBtn);
        root.getChildren().addAll(icon, title, msg, buttons);

        root.setOpacity(0);
        Scene scene = new Scene(root, 380, 300);
        scene.setFill(Color.web(AppStyles.BG_PRIMARY));
        dialog.setScene(scene);
        dialog.show();

        // FIX #1: replaced anonymous subclass {{ }} with named variable
        FadeTransition ft = new FadeTransition(Duration.millis(250), root);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void resetAllData() {
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            conn.createStatement().execute("DELETE FROM transactions");
            conn.createStatement().execute("DELETE FROM daily_budgets");
            conn.createStatement().execute("DELETE FROM budget_cycles");
            new BudgetSetupScreen(stage).show();
        } catch (SQLException e) {
            System.out.println("Reset error: " + e.getMessage());
        }
    }

    private void showChangePinDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Change PIN");
        dialog.initOwner(stage);

        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(36));
        root.setStyle(AppStyles.ROOT_BG);

        Label title = new Label("🔐  Change PIN");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.ACCENT_CYAN));

        Label oldLbl = new Label("Current PIN");
        oldLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        PasswordField oldPin = new PasswordField();
        oldPin.setPromptText("Current PIN");
        oldPin.setStyle(AppStyles.TEXT_FIELD);

        Label newLbl = new Label("New PIN (min 4 digits)");
        newLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        PasswordField newPin = new PasswordField();
        newPin.setPromptText("New PIN");
        newPin.setStyle(AppStyles.TEXT_FIELD);

        Label confLbl = new Label("Confirm New PIN");
        confLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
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
            try {
                Connection conn = DatabaseManager.getInstance().getConnection();
                ResultSet rs = conn.createStatement().executeQuery("SELECT pin FROM users LIMIT 1");
                if (rs.next() && !oldPin.getText().equals(rs.getString("pin"))) {
                    errLabel.setText("❌ Current PIN is incorrect!"); return;
                }
                if (newPin.getText().length() < 4) { errLabel.setText("PIN must be at least 4 digits!"); return; }
                if (!newPin.getText().equals(confirmPin.getText())) { errLabel.setText("❌ PINs do not match!"); return; }
                PreparedStatement ps = conn.prepareStatement("UPDATE users SET pin = ?");
                ps.setString(1, newPin.getText());
                ps.executeUpdate();
                ps.close();
                dialog.close();
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText("✅ PIN changed successfully!");
                alert.showAndWait();
            } catch (SQLException ex) {
                errLabel.setText("Error: " + ex.getMessage());
            }
        });

        root.getChildren().addAll(title, oldLbl, oldPin, newLbl, newPin, confLbl, confirmPin, errLabel, saveBtn);

        Scene scene = new Scene(root, 380, 450);
        scene.setFill(Color.web(AppStyles.BG_PRIMARY));
        dialog.setScene(scene);
        dialog.show();
    }
}