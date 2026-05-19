package com.masrofy.model;

import java.time.LocalDate;

/**
 * Represents a single financial operation or expense entry.
 * Acts as a data carrier storing expense details.
 * Linked to Category (0..* to 1) as per SDS Class Diagram.
 * @author Team Coders
 * @version 1.0
 */
public class Transaction {

    private String transactionId;
    private double amount;
    private LocalDate date;
    private String category;
    private String description;
    private String cycleId;

    /**
     * Constructor to create a new Transaction.
     * @param transactionId unique identifier
     * @param amount expense amount
     * @param date date of transaction
     * @param category expense category name
     * @param description optional description
     * @param cycleId associated budget cycle ID
     */
    public Transaction(String transactionId, double amount, LocalDate date,
                       String category, String description, String cycleId) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.date = date;
        this.category = category;
        this.description = description;
        this.cycleId = cycleId;
    }

    /**
     * Adds this transaction (logs it).
     * Referenced in SDS Sequence Diagrams (US#2, US#6, US#8).
     */
    public void addTransaction() {
        System.out.println("Transaction added: " + this);
    }

    /**
     * Deletes this transaction (marks for removal).
     * Referenced in SDS Sequence Diagrams (US#8).
     */
    public void deleteTransaction() {
        System.out.println("Transaction deleted: " + transactionId);
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public double getAmount()        { return amount; }
    public LocalDate getDate()       { return date; }
    public String getCategory()      { return category; }
    public String getDescription()   { return description; }
    public String getCycleId()       { return cycleId; }

    /**
     * Returns the Category object linked to this transaction.
     * Implements the 0..* to 1 relationship in SDS Class Diagram.
     * @return Category object matching this transaction's category string
     */
    public Category getCategoryObject() {
        for (Category c : Category.getDefaultCategories()) {
            if (c.getName().equalsIgnoreCase(category)) return c;
        }
        return new Category("cat-other", category != null ? category : "Other");
    }

    // Setters
    public void setAmount(double amount)           { this.amount = amount; }
    public void setCategory(String category)       { this.category = category; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Transaction{amount=" + amount +
                ", category=" + category + ", date=" + date + "}";
    }
}