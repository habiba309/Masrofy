package com.masrofy.ui;

import com.masrofy.model.Transaction;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsScreen {

    private final Stage stage;
    private final BudgetService budgetService;

    public AnalyticsScreen(Stage stage) {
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
        content.setMaxWidth(900);

        // Summary Card
        HBox summaryCards = createSummaryCards();
        content.getChildren().add(summaryCards);

        // Category Breakdown
        Label breakdownTitle = new Label("Spending by Category");
        breakdownTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        breakdownTitle.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        VBox categoryBreakdown = createCategoryBreakdown();
        content.getChildren().addAll(breakdownTitle, categoryBreakdown);

        // Daily Budget Info
        Label dailyTitle = new Label("Daily Budget Info");
        dailyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        dailyTitle.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        VBox dailyInfo = createDailyInfo();
        content.getChildren().addAll(dailyTitle, dailyInfo);

        HBox centerWrapper = new HBox(content);
        centerWrapper.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(content, Priority.NEVER);

        ScrollPane scroll = new ScrollPane(centerWrapper);
        scroll.setFitToWidth(true);
        scroll.setStyle(AppStyles.SCROLL);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scroll);

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — Analytics");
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

        Label pageTitle = new Label("📊  Analytics");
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
        Button addBtn = createSidebarBtn("➕  Add Expense", false);
        Button histBtn = createSidebarBtn("📋  History", false);
        Button analytBtn = createSidebarBtn("📊  Analytics", true);
        Button settBtn = createSidebarBtn("⚙️  Settings", false);

        homeBtn.setOnAction(e -> new DashboardScreen(stage).show());
        addBtn.setOnAction(e -> new ExpenseEntryScreen(stage).show());
        histBtn.setOnAction(e -> new TransactionHistoryScreen(stage).show());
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

    private HBox createSummaryCards() {
        HBox cards = new HBox(15);
        cards.setAlignment(Pos.CENTER);

        double totalSpent = budgetService.getTotalSpent();
        double remaining = budgetService.getRemainingBudget();
        double todayLimit = budgetService.getTodayLimit();

        cards.getChildren().addAll(
                createMiniCard("Total Spent", totalSpent, AppStyles.ACCENT_RED),
                createMiniCard("Remaining", remaining, AppStyles.ACCENT_GREEN),
                createMiniCard("Today's Limit", todayLimit, AppStyles.ACCENT_CYAN)
        );
        return cards;
    }

    private VBox createMiniCard(String title, double value, String color) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefWidth(140);
        card.setStyle(AppStyles.CARD + "-fx-border-color: " + color + "; -fx-border-width: 2 0 0 0;");

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        titleLabel.setFont(Font.font("Arial", 11));

        Label valueLabel = new Label(String.format("%.0f", value));
        valueLabel.setTextFill(Color.web(color));
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));

        Label egpLabel = new Label("EGP");
        egpLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        egpLabel.setFont(Font.font("Arial", 10));

        card.getChildren().addAll(titleLabel, valueLabel, egpLabel);
        return card;
    }

    private VBox createCategoryBreakdown() {
        VBox breakdown = new VBox(10);
        List<Transaction> transactions = budgetService.getAllTransactions();
        double totalSpent = budgetService.getTotalSpent();

        if (transactions.isEmpty()) {
            VBox empty = new VBox(10);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(40));
            empty.setStyle(AppStyles.CARD);
            Label msg = new Label("No transactions to analyze yet!");
            msg.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
            empty.getChildren().add(msg);
            breakdown.getChildren().add(empty);
            return breakdown;
        }

        Map<String, Double> categoryTotals = new HashMap<>();
        for (Transaction t : transactions) {
            String cat = t.getCategory() != null ? t.getCategory() : "Other";
            categoryTotals.merge(cat, t.getAmount(), Double::sum);
        }

        categoryTotals.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    double percentage = totalSpent > 0 ? (entry.getValue() / totalSpent) * 100 : 0;
                    breakdown.getChildren().add(createCategoryRow(entry.getKey(), entry.getValue(), percentage));
                });

        return breakdown;
    }

    private VBox createCategoryRow(String category, double amount, double percentage) {
        VBox row = new VBox(6);
        row.setPadding(new Insets(12));
        row.setStyle(AppStyles.CARD);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label catLabel = new Label(getCategoryEmoji(category) + " " + category);
        catLabel.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));
        catLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amountLabel = new Label(String.format("%.2f EGP (%.0f%%)", amount, percentage));
        amountLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        amountLabel.setFont(Font.font("Arial", 12));

        header.getChildren().addAll(catLabel, spacer, amountLabel);

        ProgressBar bar = new ProgressBar(percentage / 100);
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(8);
        bar.setStyle("-fx-accent: " + AppStyles.ACCENT_RED + ";");

        row.getChildren().addAll(header, bar);
        return row;
    }

    private VBox createDailyInfo() {
        VBox info = new VBox(10);
        info.setPadding(new Insets(18));
        info.setStyle(AppStyles.CARD);

        double todayLimit = budgetService.getTodayLimit();
        double todayRemaining = budgetService.getTodayRemaining();
        double totalSpent = budgetService.getTotalSpent();

        double budgetHealth = 0;
        if (budgetService.getLatestCycle() != null) {
            double total = budgetService.getLatestCycle().getTotalBudget();
            budgetHealth = total > 0 ? ((total - totalSpent) / total) * 100 : 0;
        }

        addInfoRow(info, "📅 Today's Limit", String.format("%.2f EGP", todayLimit), AppStyles.ACCENT_CYAN);
        addInfoRow(info, "💰 Today's Remaining", String.format("%.2f EGP", todayRemaining), AppStyles.ACCENT_GREEN);
        addInfoRow(info, "📊 Budget Health", String.format("%.1f%%", Math.max(0, budgetHealth)),
                budgetHealth > 50 ? AppStyles.ACCENT_GREEN : AppStyles.ACCENT_RED);

        return info;
    }

    private void addInfoRow(VBox parent, String label, String value, String color) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(5, 0, 5, 0));

        Label labelNode = new Label(label);
        labelNode.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        labelNode.setFont(Font.font("Arial", 13));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label valueNode = new Label(value);
        valueNode.setTextFill(Color.web(color));
        valueNode.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        row.getChildren().addAll(labelNode, spacer, valueNode);
        parent.getChildren().add(row);
    }

    private String getCategoryEmoji(String category) {
        if (category == null) return "💰";
        return switch (category.toLowerCase()) {
            case "food" -> "🍕";
            case "transport" -> "🚗";
            case "shopping" -> "🛍️";
            case "health" -> "💊";
            case "entertainment" -> "🎬";
            case "education" -> "📚";
            case "housing" -> "🏠";
            default -> "💰";
        };
    }
}