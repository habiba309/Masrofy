package com.masrofy.repository;

import com.masrofy.model.BudgetCycle;
import com.masrofy.model.DailyBudget;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class responsible for managing BudgetCycle and DailyBudget entities.
 *
 * <p>
 * Provides data access operations such as creating, retrieving,
 * and updating budget cycles and their associated daily budgets.
 * </p>
 *
 * <p>
 * Acts as a bridge between the business logic layer (services)
 * and the underlying SQLite database.
 * </p>
 *
 * @author Team Coders
 * @version 1.0
 */
public class CycleRepository {

    private Connection connection;

    /**
     * Constructor - gets database connection from DatabaseManager.
     */
    public CycleRepository() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Saves a new BudgetCycle to the database.
     * @param cycle the BudgetCycle to save
     */
    public void saveBudgetCycle(BudgetCycle cycle) {
        String sql = "INSERT OR REPLACE INTO budget_cycles " +
                "(cycleId, totalBudget, startDate, endDate) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, cycle.getCycleId());
            pstmt.setDouble(2, cycle.getTotalBudget());
            pstmt.setString(3, cycle.getStartDate().toString());
            pstmt.setString(4, cycle.getEndDate().toString());
            pstmt.executeUpdate();
            pstmt.close();
            System.out.println("BudgetCycle saved: " + cycle.getCycleId());
        } catch (SQLException e) {
            System.out.println("Error saving cycle: " + e.getMessage());
        }
    }

    /**
     * Retrieves all BudgetCycles from the database.
     * @return List of all BudgetCycles
     */

    public List<BudgetCycle> getBudgetCycles() {
        List<BudgetCycle> cycles = new ArrayList<>();
        String sql = "SELECT * FROM budget_cycles";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                BudgetCycle cycle = new BudgetCycle(
                        rs.getString("cycleId"),
                        rs.getDouble("totalBudget"),
                        LocalDate.parse(rs.getString("startDate")),
                        LocalDate.parse(rs.getString("endDate"))
                );
                cycles.add(cycle);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Error getting cycles: " + e.getMessage());
        }
        return cycles;
    }

    /**
     * Returns the most recent active BudgetCycle.
     * @return latest BudgetCycle or null if none exists
     */
    public BudgetCycle getLatestCycle() {
        String sql = "SELECT * FROM budget_cycles " +
                "ORDER BY startDate DESC LIMIT 1";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                BudgetCycle cycle = new BudgetCycle(
                        rs.getString("cycleId"),
                        rs.getDouble("totalBudget"),
                        LocalDate.parse(rs.getString("startDate")),
                        LocalDate.parse(rs.getString("endDate"))
                );
                rs.close();
                stmt.close();
                return cycle;
            }
        } catch (SQLException e) {
            System.out.println("Error getting latest cycle: " + e.getMessage());
        }
        return null;
    }

    /**
     * Saves a list of DailyBudgets to the database.
     * @param dailyBudgets list of DailyBudget objects to save
     */
    public void saveDailyBudgets(List<DailyBudget> dailyBudgets) {
        String sql = "INSERT OR REPLACE INTO daily_budgets " +
                "(date, safeDailyLimit, remainingAmount, rolloverAmount, cycleId) " +
                "VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            for (DailyBudget db : dailyBudgets) {
                pstmt.setString(1, db.getDate().toString());
                pstmt.setDouble(2, db.getSafeDailyLimit());
                pstmt.setDouble(3, db.getRemainingAmount());
                pstmt.setDouble(4, db.getRolloverAmount());
                pstmt.setString(5, db.getCycleId());
                pstmt.executeUpdate();
            }
            pstmt.close();
            System.out.println("DailyBudgets saved successfully!");
        } catch (SQLException e) {
            System.out.println("Error saving daily budgets: " + e.getMessage());
        }
    }

    /**
     * Retrieves DailyBudget for a specific date.
     * @param date the date to look up
     * @return DailyBudget for that date or null
     */
    public DailyBudget getDailyBudget(LocalDate date) {
        String sql = "SELECT * FROM daily_budgets WHERE date = ?";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, date.toString());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                DailyBudget db = new DailyBudget(
                        LocalDate.parse(rs.getString("date")),
                        rs.getDouble("safeDailyLimit"),
                        rs.getDouble("remainingAmount"),
                        rs.getDouble("rolloverAmount"),
                        rs.getString("cycleId")
                );
                rs.close();
                pstmt.close();
                return db;
            }
        } catch (SQLException e) {
            System.out.println("Error getting daily budget: " + e.getMessage());
        }
        return null;
    }
}