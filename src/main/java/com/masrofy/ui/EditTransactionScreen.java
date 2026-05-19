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

/**
 * Edit transaction screen.
 * Implements US#8 - Edit or Delete Transaction.
 * @author Team Coders
 * @version 1.0
 */
public class EditTransactionScreen {

    private Stage stage;
    private Transaction transaction;
    private BudgetService budgetService;

    /**
     * Constructor.
     * @param stage the main application stage
     * @param transaction the transaction to edit
     */
    public EditTransactionScreen(Stage stage, Transaction transaction) {
        this.stage = stage;
        this.transaction = transaction;
        this.budgetService = new BudgetService();
    }

    /**
     * Displays the edit transaction screen.
     */
    public void show() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #0d1117;");

        // ── Top Bar ──
        HBox topBar = createTopBar();

        // ── Content ──
        VBox content = new VBox(20);
        content.setPadding(new Insets(25));

        // ── Amount Field ──
        Label amountLabel = new Label("Amount (EGP)");
        amountLabel.setTextFill(Color.WHITE);
        amountLabel.setFont(Font.font("Arial", 14));

        TextField amountField = new TextField(
                String.valueOf(transaction.getAmount()));
        amountField.setStyle("""
            -fx-background-color: #1c2333;
            -fx-text-fill: white;
            -fx-border-color: #e94560;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 12;
            -fx-font-size: 16;
        """);

        // ── Category ──
        Label categoryLabel = new Label("Category");
        categoryLabel.setTextFill(Color.WHITE);
        categoryLabel.setFont(Font.font("Arial", 14));

        String[] categories = {
                "🍕 Food", "🚗 Transport",
                "🛍️ Shopping", "💊 Health",
                "🎬 Entertainment", "📚 Education",
                "🏠 Housing", "💰 Other"
        };

        final String[] selectedCategory = {transaction.getCategory()};
        Button[] categoryBtns = new Button[categories.length];

        GridPane categoryGrid = new GridPane();
        categoryGrid.setHgap(10);
        categoryGrid.setVgap(10);

        for (int i = 0; i < categories.length; i++) {
            final String cat = categories[i];
            final String catName = cat.substring(3);
            Button btn = new Button(cat);
            btn.setPrefWidth(160);

            // Highlight current category
            if (catName.equals(transaction.getCategory())) {
                btn.setStyle(getSelectedStyle());
            } else {
                btn.setStyle(getUnselectedStyle());
            }

            btn.setOnAction(e -> {
                for (Button b : categoryBtns) {
                    if (b != null) b.setStyle(getUnselectedStyle());
                }
                btn.setStyle(getSelectedStyle());
                selectedCategory[0] = catName;
            });

            categoryBtns[i] = btn;
            categoryGrid.add(btn, i % 2, i / 2);
        }

        // ── Description ──
        Label descLabel = new Label("Description (Optional)");
        descLabel.setTextFill(Color.WHITE);
        descLabel.setFont(Font.font("Arial", 14));

        TextField descField = new TextField(
                transaction.getDescription() != null
                        ? transaction.getDescription() : "");
        descField.setStyle("""
            -fx-background-color: #1c2333;
            -fx-text-fill: white;
            -fx-border-color: #4ecca3;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10;
        """);

        // ── Error Label ──
        Label errorLabel = new Label("");
        errorLabel.setTextFill(Color.web("#e94560"));

        // ── Save Button ──
        Button saveBtn = new Button("💾 Save Changes");
        saveBtn.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-font-size: 16;
            -fx-padding: 12 40;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);
        saveBtn.setMaxWidth(Double.MAX_VALUE);

        saveBtn.setOnAction(e -> {
            handleSave(amountField, selectedCategory[0],
                    descField.getText(), errorLabel);
        });

        content.getChildren().addAll(
                amountLabel, amountField,
                categoryLabel, categoryGrid,
                descLabel, descField,
                errorLabel, saveBtn
        );

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle(
                "-fx-background-color: #0d1117; -fx-background: #0d1117;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(topBar, scroll);

        Scene scene = new Scene(root);
        stage.setMaximized(false);
        stage.setMaximized(true);
        stage.setTitle("Masrofy - Edit Transaction");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Handles saving edited transaction.
     */
    private void handleSave(TextField amountField, String category,
                            String description, Label errorLabel) {
        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            errorLabel.setText("Please enter an amount.");
            return;
        }

        double newAmount;
        try {
            newAmount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            errorLabel.setText("Please enter a valid number.");
            return;
        }

        if (newAmount <= 0) {
            errorLabel.setText("Amount must be positive.");
            return;
        }

        // Delete old + add new
        budgetService.deleteTransaction(
                transaction.getTransactionId(), transaction.getAmount());
        budgetService.addTransaction(newAmount, category, description);

        // Go back to history
        new TransactionHistoryScreen(stage).show();
    }

    private HBox createTopBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(15, 20, 15, 20));
        bar.setStyle("-fx-background-color: #1c2333;");

        Button backBtn = new Button("← Back");
        backBtn.setStyle("""
            -fx-background-color: transparent;
            -fx-text-fill: #e94560;
            -fx-font-size: 14;
            -fx-cursor: hand;
        """);
        backBtn.setOnAction(e ->
                new TransactionHistoryScreen(stage).show());

        Label title = new Label("Edit Transaction");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setTextFill(Color.WHITE);

        bar.getChildren().addAll(backBtn, title);
        return bar;
    }

    private String getSelectedStyle() {
        return """
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-padding: 8;
            -fx-cursor: hand;
            -fx-font-size: 12;
        """;
    }

    private String getUnselectedStyle() {
        return """
            -fx-background-color: #1c2333;
            -fx-text-fill: #a8a8b3;
            -fx-border-color: #a8a8b3;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 8;
            -fx-cursor: hand;
            -fx-font-size: 12;
        """;
    }
}