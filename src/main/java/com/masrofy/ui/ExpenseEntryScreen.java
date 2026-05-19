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

public class ExpenseEntryScreen {

    private final Stage stage;
    private final BudgetService budgetService;

    public ExpenseEntryScreen(Stage stage) {
        this.stage = stage;
        this.budgetService = new BudgetService();
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle(AppStyles.ROOT_BG);

        root.setTop(createTopBar());
        root.setLeft(createSidebar());

        VBox content = new VBox(20);
        content.setPadding(new Insets(28, 32, 28, 32));
        content.setMaxWidth(760);
        content.setAlignment(Pos.TOP_CENTER);

        // Today's Limit Info
        double todayLimit = budgetService.getTodayLimit();
        double todayRemaining = budgetService.getTodayRemaining();

        VBox limitInfo = new VBox(5);
        limitInfo.setAlignment(Pos.CENTER);
        limitInfo.setPadding(new Insets(15));
        limitInfo.setStyle(AppStyles.CARD + "-fx-border-color: #4ecca3; -fx-border-width: 2;");

        Label limitTitle = new Label("Today's Remaining");
        limitTitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        limitTitle.setFont(Font.font("Arial", 13));

        Label limitValue = new Label(String.format("%.2f EGP", todayRemaining));
        limitValue.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        limitValue.setTextFill(Color.web(AppStyles.ACCENT_GREEN));

        Label limitSub = new Label(String.format("Daily Limit: %.2f EGP", todayLimit));
        limitSub.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        limitSub.setFont(Font.font("Arial", 11));

        limitInfo.getChildren().addAll(limitTitle, limitValue, limitSub);

        // Amount Field
        Label amountLabel = new Label("Amount (EGP)");
        amountLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        amountLabel.setFont(Font.font("Arial", 14));

        TextField amountField = new TextField();
        amountField.setPromptText("0.00");
        amountField.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        amountField.setStyle(AppStyles.TEXT_FIELD + "-fx-alignment: center; -fx-font-size: 20;");

        // Category
        Label categoryLabel = new Label("Category");
        categoryLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        categoryLabel.setFont(Font.font("Arial", 14));

        GridPane categoryGrid = new GridPane();
        categoryGrid.setHgap(10);
        categoryGrid.setVgap(10);

        String[] categories = {"🍕 Food", "🚗 Transport", "🛍️ Shopping", "💊 Health", "🎬 Entertainment", "📚 Education", "🏠 Housing", "💰 Other"};
        final String[] selectedCategory = {"Food"};
        Button[] categoryBtns = new Button[categories.length];

        for (int i = 0; i < categories.length; i++) {
            final String cat = categories[i];
            final String catName = cat.substring(3);
            Button btn = new Button(cat);
            btn.setPrefWidth(190);
            btn.setStyle(AppStyles.catUnselected());
            btn.setOnAction(e -> {
                for (Button b : categoryBtns) if (b != null) b.setStyle(AppStyles.catUnselected());
                btn.setStyle(AppStyles.catSelected());
                selectedCategory[0] = catName;
            });
            categoryBtns[i] = btn;
            categoryGrid.add(btn, i % 2, i / 2);
        }
        categoryBtns[0].setStyle(AppStyles.catSelected());

        // Description
        Label descLabel = new Label("Description (Optional)");
        descLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        descLabel.setFont(Font.font("Arial", 14));

        TextField descField = new TextField();
        descField.setPromptText("e.g. Lunch at restaurant");
        descField.setStyle(AppStyles.TEXT_FIELD);

        // Error
        Label errorLabel = new Label("");
        errorLabel.setTextFill(Color.web(AppStyles.ACCENT_RED));
        errorLabel.setFont(Font.font("Arial", 12));

        // Save Button
        Button saveBtn = new Button("💾 Save Expense");
        saveBtn.setStyle(AppStyles.BTN_PRIMARY);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(44);
        saveBtn.setOnMouseEntered(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        saveBtn.setOnMouseExited(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY));
        saveBtn.setOnAction(e -> {
            String amountText = amountField.getText().trim();
            if (amountText.isEmpty()) { errorLabel.setText("Please enter an amount."); return; }
            try {
                double amount = Double.parseDouble(amountText);
                budgetService.addTransaction(amount, selectedCategory[0], descField.getText());
                new DashboardScreen(stage).show();
            } catch (NumberFormatException ex) { errorLabel.setText("Please enter a valid number.");
            } catch (IllegalArgumentException ex) { errorLabel.setText(ex.getMessage());
            } catch (IllegalStateException ex) { errorLabel.setText("No active budget cycle!"); }
        });

        content.getChildren().addAll(limitInfo, amountLabel, amountField, categoryLabel, categoryGrid, descLabel, descField, errorLabel, saveBtn);

        HBox centerWrapper = new HBox(content);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(content, Priority.NEVER);

        ScrollPane scroll = new ScrollPane(centerWrapper);
        scroll.setFitToWidth(true);
        scroll.setStyle(AppStyles.SCROLL);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scroll);

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — Add Expense");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private HBox createTopBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(AppStyles.TOP_BAR);

        Label logo = new Label("م");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.setTextFill(Color.web(AppStyles.ACCENT_CYAN));
        logo.setStyle("-fx-background-color: rgba(56,139,253,0.15); -fx-background-radius: 8; -fx-padding: 4 12;");

        Label title = new Label("Masrofy");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label pageTitle = new Label("➕  Add Expense");
        pageTitle.setFont(Font.font("Arial", 13));
        pageTitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        pageTitle.setStyle("-fx-background-color: rgba(56,139,253,0.1); -fx-background-radius: 6; -fx-padding: 4 10;");

        bar.getChildren().addAll(logo, title, spacer, pageTitle);
        return bar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #010409; -fx-border-color: #21262d; -fx-border-width: 0 1 0 0; -fx-min-width: 200; -fx-pref-width: 200; -fx-max-width: 200;");

        Label sectionLabel = new Label("NAVIGATION");
        sectionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        sectionLabel.setTextFill(Color.web(AppStyles.TEXT_MUTED));
        sectionLabel.setPadding(new Insets(0, 0, 8, 10));

        Button homeBtn = createSidebarBtn("🏠  Dashboard", false);
        Button addBtn = createSidebarBtn("➕  Add Expense", true);
        Button histBtn = createSidebarBtn("📋  History", false);
        Button analytBtn = createSidebarBtn("📊  Analytics", false);
        Button settBtn = createSidebarBtn("⚙️  Settings", false);

        homeBtn.setOnAction(e -> new DashboardScreen(stage).show());
        histBtn.setOnAction(e -> new TransactionHistoryScreen(stage).show());
        analytBtn.setOnAction(e -> new AnalyticsScreen(stage).show());
        settBtn.setOnAction(e -> new SettingsScreen(stage).show());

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
        btn.setStyle(active ? AppStyles.navBtnActive() : AppStyles.navBtnInactive());
        if (!active) {
            btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(56,139,253,0.06); -fx-text-fill: #e6edf3; -fx-font-size: 13; -fx-padding: 10 18; -fx-cursor: hand; -fx-background-radius: 8; -fx-alignment: CENTER_LEFT;"));
            btn.setOnMouseExited(e -> btn.setStyle(AppStyles.navBtnInactive()));
        }
        return btn;
    }
}