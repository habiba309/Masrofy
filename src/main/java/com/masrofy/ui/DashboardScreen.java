package com.masrofy.ui;

import com.masrofy.model.BudgetCycle;
import com.masrofy.model.Transaction;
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
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;

import java.util.List;

/**
 * Main dashboard screen — desktop layout with sidebar navigation.
 * @author Team Coders
 * @version 2.0
 */
public class DashboardScreen {

    // FIX #4: made fields final (warnings resolved)
    private final Stage stage;
    private final BudgetService budgetService;

    private Label dailyLimitLabel;
    private Label totalSpentLabel;
    private Label remainingLabel;
    private Label cycleInfoLabel;
    private VBox transactionsList;

    public DashboardScreen(Stage stage) {
        this.stage = stage;
        this.budgetService = new BudgetService();
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setStyle(AppStyles.ROOT_BG);

        root.setTop(createTopBar());
        root.setLeft(createSidebar());

        VBox content = new VBox(22);
        content.setPadding(new Insets(28, 32, 28, 32));
        content.setStyle(AppStyles.ROOT_BG);

        HBox statsRow = createStatsRow();

        HBox mainRow = new HBox(20);
        VBox.setVgrow(mainRow, Priority.ALWAYS);

        VBox pieSection = createPieChart();
        HBox.setHgrow(pieSection, Priority.ALWAYS);

        VBox txSection = createTransactionsSection();
        txSection.setPrefWidth(380);
        txSection.setMinWidth(320);

        mainRow.getChildren().addAll(pieSection, txSection);
        content.getChildren().addAll(statsRow, mainRow);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(AppStyles.SCROLL);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setCenter(scroll);

        refreshData();

        Scene scene = new Scene(root);
        stage.setTitle("Masrofy — Dashboard");
        stage.setScene(scene);
        stage.setWidth(javafx.stage.Screen.getPrimary().getVisualBounds().getWidth());
        stage.setHeight(javafx.stage.Screen.getPrimary().getVisualBounds().getHeight());
        stage.setMaximized(true);
        stage.show();
    }

    // ═══════════════════════════════════════════
    //  TOP BAR
    // ═══════════════════════════════════════════
    private HBox createTopBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(AppStyles.TOP_BAR);

        Label logo = new Label("م");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logo.setTextFill(Color.web(AppStyles.ACCENT_CYAN));
        // FIX #3: replaced broken text-block concatenation with plain string concatenation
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

        cycleInfoLabel = new Label("");
        cycleInfoLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        cycleInfoLabel.setFont(Font.font("Arial", 13));

        Button addBtn = new Button("＋  Add Expense");
        addBtn.setStyle(AppStyles.BTN_PRIMARY);
        addBtn.setOnMouseEntered(e -> addBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        addBtn.setOnMouseExited(e -> addBtn.setStyle(AppStyles.BTN_PRIMARY));
        addBtn.setOnAction(e -> showAddExpensePopup());

        bar.getChildren().addAll(logo, title, spacer, cycleInfoLabel, addBtn);
        return bar;
    }

    // ═══════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════
    private VBox createSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        // FIX #3: text blocks with no concatenation are fine — kept as-is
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

        Button homeBtn   = createSidebarBtn("🏠  Dashboard",  true);
        Button addBtn    = createSidebarBtn("➕  Add Expense", false);
        Button histBtn   = createSidebarBtn("📋  History",    false);
        Button analytBtn = createSidebarBtn("📊  Analytics",  false);
        Button settBtn   = createSidebarBtn("⚙️  Settings",   false);

        addBtn.setOnAction(e -> showAddExpensePopup());
        histBtn.setOnAction(e -> new TransactionHistoryScreen(stage).show());
        analytBtn.setOnAction(e -> new AnalyticsScreen(stage).show());
        settBtn.setOnAction(e -> new SettingsScreen(stage).show());

        Region spring = new Region();
        VBox.setVgrow(spring, Priority.ALWAYS);

        Label versionLbl = new Label("v1.0  •  Team Coders");
        versionLbl.setFont(Font.font("Arial", 10));
        versionLbl.setTextFill(Color.web(AppStyles.TEXT_MUTED));
        versionLbl.setPadding(new Insets(0, 0, 0, 10));

        sidebar.getChildren().addAll(
                sectionLabel,
                homeBtn, addBtn, histBtn, analytBtn, settBtn,
                spring, versionLbl
        );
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

    // ═══════════════════════════════════════════
    //  STATS ROW (3 horizontal cards)
    // ═══════════════════════════════════════════
    private HBox createStatsRow() {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox dailyCard = createStatCard(
                "📅  Today's Safe Limit", "0.00 EGP",
                AppStyles.ACCENT_CYAN, "#1f6feb");
        dailyLimitLabel = (Label) dailyCard.getChildren().get(1);
        HBox.setHgrow(dailyCard, Priority.ALWAYS);

        VBox spentCard = createStatCard(
                "💸  Total Spent", "0.00 EGP",
                AppStyles.ACCENT_RED, "#da3633");
        totalSpentLabel = (Label) spentCard.getChildren().get(1);
        HBox.setHgrow(spentCard, Priority.ALWAYS);

        VBox remainCard = createStatCard(
                "💰  Remaining Budget", "0.00 EGP",
                AppStyles.ACCENT_GREEN, "#238636");
        remainingLabel = (Label) remainCard.getChildren().get(1);
        HBox.setHgrow(remainCard, Priority.ALWAYS);

        animateCardIn(dailyCard, 0);
        animateCardIn(spentCard, 80);
        animateCardIn(remainCard, 160);

        row.getChildren().addAll(dailyCard, spentCard, remainCard);
        return row;
    }

    private VBox createStatCard(String title, String value,
                                String valueColor, String borderTop) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));

        // FIX #3: use plain concatenation instead of broken mid-string text block
        card.setStyle(
                "-fx-background-color: #1c2333;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: " + borderTop + ";" +
                        "-fx-border-width: 2 0 0 0;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);"
        );

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        titleLabel.setFont(Font.font("Arial", 13));

        Label valueLabel = new Label(value);
        valueLabel.setTextFill(Color.web(valueColor));
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));

        card.getChildren().addAll(titleLabel, valueLabel);

        String hoverCardStyle =
                "-fx-background-color: #242f43;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: " + valueColor + ";" +
                        "-fx-border-width: 2 0 0 0;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 4);";

        String normalCardStyle =
                "-fx-background-color: #1c2333;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: " + borderTop + ";" +
                        "-fx-border-width: 2 0 0 0;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 8, 0, 0, 2);";

        card.setOnMouseEntered(e -> {
            card.setStyle(hoverCardStyle);
            // FIX #1: replaced anonymous subclass {{ }} with named variable
            ScaleTransition stIn = new ScaleTransition(Duration.millis(150), card);
            stIn.setToX(1.02);
            stIn.setToY(1.02);
            stIn.play();
        });

        card.setOnMouseExited(e -> {
            card.setStyle(normalCardStyle);
            // FIX #1: replaced anonymous subclass {{ }} with named variable
            ScaleTransition stOut = new ScaleTransition(Duration.millis(150), card);
            stOut.setToX(1.0);
            stOut.setToY(1.0);
            stOut.play();
        });

        return card;
    }

    // ═══════════════════════════════════════════
    //  PIE CHART
    // ═══════════════════════════════════════════
    private VBox createPieChart() {
        VBox section = new VBox(14);

        Label title = new Label("📊  Spending by Category");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        title.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        List<Transaction> transactions = budgetService.getAllTransactions();

        if (transactions.isEmpty()) {
            VBox empty = new VBox(8);
            empty.setAlignment(Pos.CENTER);
            empty.setPadding(new Insets(40));
            empty.setStyle(AppStyles.CARD);
            Label icon = new Label("📉");
            icon.setFont(Font.font(32));
            Label msg = new Label("No spending data yet");
            msg.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
            msg.setFont(Font.font("Arial", 14));
            empty.getChildren().addAll(icon, msg);
            section.getChildren().addAll(title, empty);
            VBox.setVgrow(empty, Priority.ALWAYS);
            return section;
        }

        java.util.Map<String, Double> categoryTotals = new java.util.HashMap<>();
        for (Transaction t : transactions) {
            String cat = t.getCategory() != null ? t.getCategory() : "Other";
            categoryTotals.merge(cat, t.getAmount(), Double::sum);
        }

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        categoryTotals.forEach((cat, amount) ->
                pieData.add(new PieChart.Data(
                        cat + " (" + String.format("%.0f EGP", amount) + ")", amount)));

        PieChart chart = new PieChart(pieData);
        chart.setLegendVisible(true);
        chart.setLabelsVisible(true);
        chart.setPrefHeight(320);
        chart.setStyle("-fx-background-color: transparent;");

        VBox chartCard = new VBox(chart);
        chartCard.setStyle(AppStyles.CARD);
        chartCard.setPadding(new Insets(16));
        VBox.setVgrow(chartCard, Priority.ALWAYS);

        section.getChildren().addAll(title, chartCard);
        VBox.setVgrow(section, Priority.ALWAYS);
        return section;
    }

    // ═══════════════════════════════════════════
    //  RECENT TRANSACTIONS
    // ═══════════════════════════════════════════
    private VBox createTransactionsSection() {
        VBox section = new VBox(12);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Recent Transactions");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        title.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button seeAllBtn = new Button("See All →");
        seeAllBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #388bfd;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-size: 13;" +
                        "-fx-border-color: transparent;" +
                        "-fx-padding: 4 0;"
        );
        seeAllBtn.setOnMouseEntered(e -> seeAllBtn.setTextFill(Color.web(AppStyles.ACCENT_CYAN)));
        seeAllBtn.setOnMouseExited(e -> seeAllBtn.setTextFill(Color.web(AppStyles.ACCENT_BLUE)));
        seeAllBtn.setOnAction(e -> new TransactionHistoryScreen(stage).show());

        header.getChildren().addAll(title, spacer, seeAllBtn);

        transactionsList = new VBox(8);
        section.getChildren().addAll(header, transactionsList);
        return section;
    }

    // ═══════════════════════════════════════════
    //  REFRESH DATA
    // ═══════════════════════════════════════════
    public void refreshData() {
        double dailyLimit = budgetService.getTodayLimit();
        double totalSpent = budgetService.getTotalSpent();
        double remaining  = budgetService.getRemainingBudget();

        animateValue(dailyLimitLabel, dailyLimit, AppStyles.ACCENT_CYAN);
        animateValue(totalSpentLabel, totalSpent, AppStyles.ACCENT_RED);
        animateValue(remainingLabel, remaining,
                remaining >= 0 ? AppStyles.ACCENT_GREEN : AppStyles.ACCENT_RED);

        BudgetCycle cycle = budgetService.getLatestCycle();
        if (cycle != null) {
            long daysLeft = cycle.getRemainingDays();
            if (daysLeft <= 1) {
                cycleInfoLabel.setText("🏁 FINAL DAY");
                cycleInfoLabel.setStyle(
                        "-fx-background-color: rgba(248,81,73,0.15);" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 4 10;" +
                                "-fx-text-fill: #f85149;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 12;"
                );
            } else {
                cycleInfoLabel.setText("📅  " + daysLeft + " days left in cycle");
                cycleInfoLabel.setStyle(
                        "-fx-background-color: rgba(56,139,253,0.1);" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 4 10;" +
                                "-fx-text-fill: #8b949e;" +
                                "-fx-font-size: 12;"
                );
            }
        }

        transactionsList.getChildren().clear();
        List<Transaction> transactions = budgetService.getAllTransactions();

        if (transactions.isEmpty()) {
            VBox emptyBox = new VBox(6);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(30));
            emptyBox.setStyle(AppStyles.CARD);
            Label el = new Label("No transactions yet. Click ＋ Add Expense to start!");
            el.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
            el.setFont(Font.font("Arial", 13));
            emptyBox.getChildren().add(el);
            transactionsList.getChildren().add(emptyBox);
        } else {
            int count = Math.min(6, transactions.size());
            for (int i = 0; i < count; i++) {
                transactionsList.getChildren().add(
                        createTransactionRow(transactions.get(i), i));
            }
        }
    }

    public void displayDailyLimit() {
        animateValue(dailyLimitLabel, budgetService.getTodayLimit(), AppStyles.ACCENT_CYAN);
    }

    private void animateValue(Label label, double value, String color) {
        label.setTextFill(Color.web(color));
        label.setText(String.format("%.2f EGP", value));
        FadeTransition ft = new FadeTransition(Duration.millis(300), label);
        ft.setFromValue(0.4);
        ft.setToValue(1.0);
        ft.play();
    }

    private void animateCardIn(VBox card, int delayMs) {
        card.setOpacity(0);
        card.setTranslateY(16);

        FadeTransition fade = new FadeTransition(Duration.millis(380), card);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setDelay(Duration.millis(delayMs));

        TranslateTransition slide = new TranslateTransition(Duration.millis(380), card);
        slide.setFromY(16);
        slide.setToY(0);
        slide.setDelay(Duration.millis(delayMs));

        fade.play();
        slide.play();
    }

    private VBox createTransactionRow(Transaction t, int index) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(13, 16, 13, 16));
        row.setStyle(AppStyles.CARD);

        StackPane iconBg = new StackPane();
        iconBg.setMinSize(40, 40);
        iconBg.setMaxSize(40, 40);
        iconBg.setStyle(
                "-fx-background-color: rgba(56,139,253,0.12);" +
                        "-fx-background-radius: 10;"
        );
        Label icon = new Label(getCategoryEmoji(t.getCategory()));
        icon.setFont(Font.font(17));
        iconBg.getChildren().add(icon);

        VBox info = new VBox(3);
        Label catLabel = new Label(t.getCategory());
        catLabel.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));
        catLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        Label dateLabel = new Label(t.getDate().toString());
        dateLabel.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        dateLabel.setFont(Font.font("Arial", 11));

        info.getChildren().addAll(catLabel, dateLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label amount = new Label(String.format("-%.2f EGP", t.getAmount()));
        amount.setTextFill(Color.web(AppStyles.ACCENT_RED));
        amount.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        row.getChildren().addAll(iconBg, info, spacer, amount);

        VBox wrapper = new VBox(row);
        row.setOnMouseEntered(e -> row.setStyle(AppStyles.CARD_HOVER));
        row.setOnMouseExited(e -> row.setStyle(AppStyles.CARD));

        animateCardIn(wrapper, index * 60);
        return wrapper;
    }

    // ═══════════════════════════════════════════
    //  ADD EXPENSE POPUP
    // ═══════════════════════════════════════════
    private void showAddExpensePopup() {
        Stage popup = new Stage();
        popup.initOwner(stage);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.TRANSPARENT);

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setMaxWidth(460);
        content.setStyle(
                "-fx-background-color: #1c2333;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 40, 0, 0, 0);" +
                        "-fx-border-color: #30363d;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-width: 1;"
        );

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("➕  Add Expense");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.web(AppStyles.TEXT_PRIMARY));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #8b949e;" +
                        "-fx-font-size: 16;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: transparent;"
        );
        closeBtn.setOnMouseEntered(e -> closeBtn.setTextFill(Color.web(AppStyles.ACCENT_RED)));
        closeBtn.setOnMouseExited(e -> closeBtn.setTextFill(Color.web(AppStyles.TEXT_SECONDARY)));
        closeBtn.setOnAction(e -> popup.close());
        header.getChildren().addAll(title, spacer, closeBtn);

        double remaining = budgetService.getTodayRemaining();
        Label remainInfo = new Label(String.format("💰  Today's Remaining: %.2f EGP", remaining));
        remainInfo.setTextFill(Color.web(AppStyles.ACCENT_GREEN));
        remainInfo.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        remainInfo.setStyle(
                "-fx-background-color: rgba(63,185,80,0.1);" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 8 12;"
        );

        Label amountLbl = new Label("Amount (EGP)");
        amountLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        amountLbl.setFont(Font.font("Arial", 13));

        TextField amountField = new TextField();
        amountField.setPromptText("0.00");
        amountField.setStyle(AppStyles.TEXT_FIELD + "-fx-font-size: 20; -fx-alignment: center;");

        Label catLbl = new Label("Category");
        catLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        catLbl.setFont(Font.font("Arial", 13));

        String[] categories = {
                "🍕 Food", "🚗 Transport",
                "🛍️ Shopping", "💊 Health",
                "🎬 Entertainment", "📚 Education",
                "🏠 Housing", "💰 Other"
        };
        final String[] selectedCat = {"Food"};
        Button[] catBtns = new Button[categories.length];

        GridPane catGrid = new GridPane();
        catGrid.setHgap(8);
        catGrid.setVgap(8);

        for (int i = 0; i < categories.length; i++) {
            final String cat = categories[i];
            final String catName = cat.substring(3);
            Button btn = new Button(cat);
            btn.setPrefWidth(190);
            btn.setStyle(AppStyles.catUnselected());
            btn.setOnAction(e -> {
                for (Button b : catBtns) if (b != null) b.setStyle(AppStyles.catUnselected());
                btn.setStyle(AppStyles.catSelected());
                selectedCat[0] = catName;
            });
            catBtns[i] = btn;
            catGrid.add(btn, i % 2, i / 2);
        }
        catBtns[0].setStyle(AppStyles.catSelected());

        Label descLbl = new Label("Description (Optional)");
        descLbl.setTextFill(Color.web(AppStyles.TEXT_SECONDARY));
        descLbl.setFont(Font.font("Arial", 13));

        TextField descField = new TextField();
        descField.setPromptText("e.g. Lunch at restaurant");
        descField.setStyle(AppStyles.TEXT_FIELD);

        Label errorLbl = new Label("");
        errorLbl.setTextFill(Color.web(AppStyles.ACCENT_RED));
        errorLbl.setFont(Font.font("Arial", 12));

        Button saveBtn = new Button("💾  Save Expense");
        saveBtn.setStyle(AppStyles.BTN_PRIMARY);
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(44);
        saveBtn.setOnMouseEntered(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY_HOVER));
        saveBtn.setOnMouseExited(e -> saveBtn.setStyle(AppStyles.BTN_PRIMARY));

        saveBtn.setOnAction(e -> {
            String amtTxt = amountField.getText().trim();
            if (amtTxt.isEmpty()) { errorLbl.setText("Please enter an amount."); return; }
            try {
                double amt = Double.parseDouble(amtTxt);
                budgetService.addTransaction(amt, selectedCat[0], descField.getText());
                popup.close();
                refreshData();
            } catch (NumberFormatException ex) {
                errorLbl.setText("Please enter a valid number.");
            } catch (IllegalArgumentException ex) {
                errorLbl.setText(ex.getMessage());
            }
        });

        content.getChildren().addAll(
                header, remainInfo,
                amountLbl, amountField,
                catLbl, catGrid,
                descLbl, descField,
                errorLbl, saveBtn
        );

        StackPane popupRoot = new StackPane(content);
        popupRoot.setStyle("-fx-background-color: transparent;");
        popupRoot.setPadding(new Insets(20));

        Scene popupScene = new Scene(popupRoot);
        popupScene.setFill(Color.TRANSPARENT);
        popup.setScene(popupScene);

        // FIX #2: replaced anonymous subclass {{ }} with named variables
        content.setTranslateY(40);
        content.setOpacity(0);

        FadeTransition popupFade = new FadeTransition(Duration.millis(250), content);
        popupFade.setFromValue(0);
        popupFade.setToValue(1);
        popupFade.play();

        TranslateTransition popupSlide = new TranslateTransition(Duration.millis(250), content);
        popupSlide.setFromY(40);
        popupSlide.setToY(0);
        popupSlide.play();

        popup.show();
        popup.setX(stage.getX() + stage.getWidth() / 2 - 240);
        popup.setY(stage.getY() + stage.getHeight() / 2 - 380);
    }

    private String getCategoryEmoji(String category) {
        if (category == null) return "💰";
        return switch (category.toLowerCase()) {
            case "food"          -> "🍕";
            case "transport"     -> "🚗";
            case "shopping"      -> "🛍️";
            case "health"        -> "💊";
            case "entertainment" -> "🎬";
            case "education"     -> "📚";
            case "housing"       -> "🏠";
            default              -> "💰";
        };
    }
}