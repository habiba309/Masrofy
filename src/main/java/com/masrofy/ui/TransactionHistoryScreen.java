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
import java.util.List;

public class TransactionHistoryScreen {

    private final Stage stage;
    private final BudgetService budgetService;
    private VBox transactionsList;

    public TransactionHistoryScreen(Stage stage) {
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

        // Summary Section
        HBox summaryBar = createSummaryBar();
        content.getChildren().add(summaryBar);

        transactionsList = new VBox(10);
        ScrollPane scroll = new ScrollPane(transactionsList);
        scroll.setFitToWidth(true);
        scroll.setStyle(AppStyles.SCROLL);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        content.getChildren().add(scroll);

        root.setCenter(content);
        loadTransactions();

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — History");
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

        Label pageTitle = new Label("📋  Transaction History");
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
        Button histBtn = createSidebarBtn("📋  History", true);
        Button analytBtn = createSidebarBtn("📊  Analytics", false);
        Button settBtn = createSidebarBtn("⚙️  Settings", false);

        homeBtn.setOnAction(e -> new DashboardScreen(stage).show());
        addBtn.setOnAction(e -> new ExpenseEntryScreen(stage).show());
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

    private HBox createSummaryBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(15));
        bar.setStyle(AppStyles.CARD);

        double totalSpent = budgetService.getTotalSpent();
        double remaining = budgetService.getRemainingBudget();

        VBox spentBox = new VBox(3);
        spentBox.setAlignment(Pos.CENTER);
        Label spentTitle = new Label("Total Spent");
        spentTitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        spentTitle.setFont(Font.font("Arial", 11));
        Label spentValue = new Label(String.format("%.2f EGP", totalSpent));
        spentValue.setTextFill(Color.web(AppStyles.ACCENT_RED));
        spentValue.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        spentBox.getChildren().addAll(spentTitle, spentValue);

        Separator sep = new Separator();
        sep.setOrientation(javafx.geometry.Orientation.VERTICAL);

        VBox remainBox = new VBox(3);
        remainBox.setAlignment(Pos.CENTER);
        Label remainTitle = new Label("Remaining");
        remainTitle.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        remainTitle.setFont(Font.font("Arial", 11));
        Label remainValue = new Label(String.format("%.2f EGP", remaining));
        remainValue.setTextFill(Color.web(AppStyles.ACCENT_GREEN));
        remainValue.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        remainBox.getChildren().addAll(remainTitle, remainValue);

        bar.getChildren().addAll(spentBox, sep, remainBox);
        return bar;
    }

    private void loadTransactions() {
        transactionsList.getChildren().clear();
        List<Transaction> transactions = budgetService.getAllTransactions();

        if (transactions.isEmpty()) {
            VBox emptyState = new VBox(15);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(50));
            emptyState.setStyle(AppStyles.CARD);

            Label icon = new Label("📭");
            icon.setFont(Font.font(50));

            Label msg = new Label("No Transactions Found");
            msg.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            msg.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

            Label sub = new Label("Start tracking your expenses!");
            sub.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
            sub.setFont(Font.font("Arial", 13));

            Button addBtn = new Button("➕  Add First Expense");
            addBtn.setStyle(AppStyles.BTN_PRIMARY);
            addBtn.setPrefWidth(220);
            addBtn.setOnMouseEntered(e -> addBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
            addBtn.setOnMouseExited(e -> addBtn.setStyle(AppStyles.BTN_PRIMARY));
            addBtn.setOnAction(e -> new ExpenseEntryScreen(stage).show());

            emptyState.getChildren().addAll(icon, msg, sub, addBtn);
            transactionsList.getChildren().add(emptyState);
            return;
        }

        for (Transaction t : transactions) {
            transactionsList.getChildren().add(createTransactionCard(t));
        }
    }

    private VBox createTransactionCard(Transaction t) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setStyle(AppStyles.CARD);

        HBox row1 = new HBox(10);
        row1.setAlignment(Pos.CENTER_LEFT);
        Label categoryLabel = new Label(getCategoryEmoji(t.getCategory()) + " " + t.getCategory());
        categoryLabel.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));
        categoryLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label amountLabel = new Label(String.format("-%.2f EGP", t.getAmount()));
        amountLabel.setTextFill(Color.web(AppStyles.ACCENT_RED));
        amountLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        row1.getChildren().addAll(categoryLabel, spacer, amountLabel);

        HBox row2 = new HBox(10);
        row2.setAlignment(Pos.CENTER_LEFT);
        Label dateLabel = new Label("📅 " + t.getDate().toString());
        dateLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        dateLabel.setFont(Font.font("Arial", 11));
        Label descLabel = new Label(t.getDescription() != null && !t.getDescription().isEmpty() ? "• " + t.getDescription() : "");
        descLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        descLabel.setFont(Font.font("Arial", 11));
        row2.getChildren().addAll(dateLabel, descLabel);

        HBox row3 = new HBox(10);
        row3.setAlignment(Pos.CENTER_RIGHT);
        Button editBtn = new Button("✏️ Edit");
        editBtn.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #4ecca3; -fx-background-radius: 5; -fx-padding: 5 15; -fx-cursor: hand; -fx-font-size: 11;");
        Button deleteBtn = new Button("🗑️ Delete");
        deleteBtn.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #e94560; -fx-background-radius: 5; -fx-padding: 5 15; -fx-cursor: hand; -fx-font-size: 11;");

        editBtn.setOnAction(e -> new EditTransactionScreen(stage, t).show());
        deleteBtn.setOnAction(e -> handleDelete(t));
        row3.getChildren().addAll(editBtn, deleteBtn);

        card.getChildren().addAll(row1, row2, row3);
        return card;
    }

    private void handleDelete(Transaction t) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Transaction");
        confirm.setHeaderText("Are you sure?");
        confirm.setContentText("This will delete this transaction and update your daily limit.");
        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                budgetService.deleteTransaction(t.getTransactionId(), t.getAmount());
                loadTransactions();
            }
        });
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