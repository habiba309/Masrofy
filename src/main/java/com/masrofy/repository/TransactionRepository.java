package com.masrofy.repository;

import com.masrofy.model.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class responsible for managing Transaction entities in the database.
 * <p>
 * Provides CRUD operations such as saving, retrieving, filtering,
 * and deleting transactions, in addition to calculating total spending.
 * </p>
 *
 * <p>
 * This class interacts directly with the SQLite database using JDBC.
 * </p>
 *
 * @author Team Coders
 * @version 1.0
 */
public class TransactionRepository {

    private Connection connection;

    /**
     * Constructor - gets database connection from DatabaseManager.
     */
    public TransactionRepository() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Saves a new Transaction to the database.
     * @param t the Transaction to save
     */
    public void saveTransaction(Transaction t) {
        String sql = "INSERT OR REPLACE INTO transactions " +
                "(transactionId, amount, date, category, description, cycleId) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, t.getTransactionId());
            pstmt.setDouble(2, t.getAmount());
            pstmt.setString(3, t.getDate().toString());
            pstmt.setString(4, t.getCategory());
            pstmt.setString(5, t.getDescription());
            pstmt.setString(6, t.getCycleId());
            pstmt.executeUpdate();
            pstmt.close();
            System.out.println("Transaction saved: " + t.getTransactionId());
        } catch (SQLException e) {
            System.out.println("Error saving transaction: " + e.getMessage());
        }
    }

    /**
     * Retrieves all Transactions from the database.
     * @return List of all Transactions
     */
    public List<Transaction> getTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY date DESC";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transactionId"),
                        rs.getDouble("amount"),
                        LocalDate.parse(rs.getString("date")),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("cycleId")
                );
                transactions.add(t);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error getting transactions: " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Retrieves all Transactions for a specific cycle.
     * @param cycleId the cycle ID to filter by
     * @return List of Transactions for that cycle
     */
    public List<Transaction> getTransactionsByCycle(String cycleId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE cycleId = ? ORDER BY date DESC";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, cycleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getString("transactionId"),
                        rs.getDouble("amount"),
                        LocalDate.parse(rs.getString("date")),
                        rs.getString("category"),
                        rs.getString("description"),
                        rs.getString("cycleId")
                );
                transactions.add(t);
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.out.println("Error getting transactions by cycle: " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Deletes a Transaction from the database by ID.
     * @param transactionId the ID of transaction to delete
     */
    public void deleteTransaction(String transactionId) {
        String sql = "DELETE FROM transactions WHERE transactionId = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, transactionId);
            pstmt.executeUpdate();
            pstmt.close();
            System.out.println("Transaction deleted: " + transactionId);
        } catch (SQLException e) {
            System.out.println("Error deleting transaction: " + e.getMessage());
        }
    }

    /**
     * Calculates the total amount spent within a specific budget cycle.
     *
     * <p>
     * This method executes an SQL aggregation query using SUM(amount)
     * to compute total expenses associated with the given cycle ID.
     * </p>
     *
     * @param cycleId the unique identifier of the budget cycle
     * @return total amount spent, or 0.0 if no transactions exist
     */
    public double getTotalSpent(String cycleId) {
        String sql = "SELECT SUM(amount) as total FROM transactions WHERE cycleId = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, cycleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                double total = rs.getDouble("total");
                rs.close();
                pstmt.close();
                return total;
            }
        } catch (SQLException e) {
            System.out.println("Error calculating total: " + e.getMessage());
        }
        return 0.0;
    }
}