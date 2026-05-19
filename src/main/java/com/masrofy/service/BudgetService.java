package com.masrofy.service;

import com.masrofy.model.*;
import com.masrofy.repository.CycleRepository;
import com.masrofy.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * Core business logic service for Masrofy.
 * <p>
 * This service layer connects the UI layer with the data layer (repositories).
 * It handles all business rules such as budget creation, expense tracking,
 * daily limits calculation, rollover logic, and notifications.
 * </p>
 *
 * <p>
 * Supported User Stories:
 * <ul>
 *     <li>US#1 - Set Initial Budget Cycle</li>
 *     <li>US#2 - Rapid Expense Logging</li>
 *     <li>US#3 - Dynamic Daily Limit View</li>
 *     <li>US#5 - Daily Rollover Management</li>
 *     <li>US#6 - Budget Threshold Notification</li>
 *     <li>US#8 - Edit/Delete Transaction</li>
 * </ul>
 * </p>
 *
 * @author Team Coders
 * @version 1.0
 */

public class BudgetService {

    private CycleRepository cycleRepo;
    private TransactionRepository transactionRepo;

    /**
     * Constructor - initializes repositories.
     */
    public BudgetService() {
        this.cycleRepo = new CycleRepository();
        this.transactionRepo = new TransactionRepository();
    }

    // ─────────────────────────────────────────
    // US#1 - Set Initial Budget Cycle
    // ─────────────────────────────────────────

    /**
     * Creates a new budget cycle and generates daily budgets.
     * @param totalBudget total allowance amount
     * @param startDate cycle start date
     * @param endDate cycle end date
     * @return created BudgetCycle
     */
    public BudgetCycle createBudgetCycle(double totalBudget,
                                         LocalDate startDate,
                                         LocalDate endDate) {
        // Validate input
        if (totalBudget <= 0) {
            throw new IllegalArgumentException("Allowance must be a positive number.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }

        // Create cycle
        String cycleId = UUID.randomUUID().toString();
        BudgetCycle cycle = new BudgetCycle(cycleId, totalBudget, startDate, endDate);

        // Save cycle
        cycleRepo.saveBudgetCycle(cycle);

        // Generate and save daily budgets
        List<DailyBudget> dailyBudgets = generateDailyBudgets(cycle);
        cycleRepo.saveDailyBudgets(dailyBudgets);

        System.out.println("Budget cycle created: " + cycleId);
        return cycle;
    }

    /**
     * Generates a DailyBudget for each day in the cycle.
     * @param cycle the BudgetCycle to generate for
     * @return list of DailyBudget objects
     */
    private List<DailyBudget> generateDailyBudgets(BudgetCycle cycle) {
        List<DailyBudget> list = new ArrayList<>();
        double dailyLimit = cycle.calculateDailyLimit();
        LocalDate current = cycle.getStartDate();

        while (!current.isAfter(cycle.getEndDate())) {
            DailyBudget db = new DailyBudget(
                    current, dailyLimit, dailyLimit, 0.0, cycle.getCycleId()
            );
            list.add(db);
            current = current.plusDays(1);
        }
        return list;
    }

    /**
     * Returns the latest active budget cycle.
     * @return BudgetCycle or null
     */
    public BudgetCycle getLatestCycle() {
        return cycleRepo.getLatestCycle();
    }

    // ─────────────────────────────────────────
    // US#2 - Rapid Expense Logging
    // ─────────────────────────────────────────

    /**
     * Adds a new expense transaction.
     * @param amount expense amount
     * @param category expense category
     * @param description optional description
     * @return created Transaction
     */
    public Transaction addTransaction(double amount,
                                      String category,
                                      String description) {
        // Validate
        if (amount <= 0) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }

        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) {
            throw new IllegalStateException("No active budget cycle found.");
        }

        // Create and save transaction
        String transactionId = UUID.randomUUID().toString();
        Transaction t = new Transaction(
                transactionId, amount, LocalDate.now(),
                category, description, cycle.getCycleId()
        );
        transactionRepo.saveTransaction(t);

        // Update daily budget
        updateDailyBudget(cycle, amount);

        // Check notification threshold
        checkNotification(cycle);

        return t;
    }

    /**
     * Public method to update remaining budget for today.
     * Referenced in SDS Sequence Diagrams (US#2, US#5, US#6, US#8).
     * @param spentAmount amount to deduct from today's remaining budget
     */
    public void updateRemainingBudget(double spentAmount) {
        BudgetCycle cycle = getLatestCycle();
        if (cycle != null) {
            updateDailyBudget(cycle, spentAmount);
        }
    }

    /**
     * Updates remaining amount in today's daily budget.
     * @param cycle active budget cycle
     * @param spentAmount amount just spent
     */
    private void updateDailyBudget(BudgetCycle cycle, double spentAmount) {
        DailyBudget today = cycleRepo.getDailyBudget(LocalDate.now());
        if (today != null) {
            double newRemaining = today.getRemainingAmount() - spentAmount;
            today.setRemainingAmount(newRemaining);
            List<DailyBudget> list = new ArrayList<>();
            list.add(today);
            cycleRepo.saveDailyBudgets(list);
            System.out.println("Daily budget updated. Remaining: " + newRemaining);
        }
    }

    // ─────────────────────────────────────────
    // US#3 - Dynamic Daily Limit View
    // ─────────────────────────────────────────

    /**
     * Returns today's safe daily limit (dynamic: recalculates based on remaining
     * cycle budget spread over remaining days, including rollover).
     * US#3 - Dynamic Daily Limit View.
     * @return daily limit amount or 0
     */
    public double getTodayLimit() {
        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) return 0.0;

        // Dynamic calculation: remaining budget / remaining days
        double totalSpent = transactionRepo.getTotalSpent(cycle.getCycleId());
        double remainingBudget = cycle.getTotalBudget() - totalSpent;
        long remainingDays = cycle.getRemainingDays();
        if (remainingDays <= 0) return 0.0;

        double dynamicLimit = remainingBudget / remainingDays;

        // Also update the DB record so it stays consistent
        DailyBudget today = cycleRepo.getDailyBudget(LocalDate.now());
        if (today != null && today.getSafeDailyLimit() != dynamicLimit) {
            today.updateLimit(dynamicLimit);
            today.setRemainingAmount(dynamicLimit);
            List<DailyBudget> list = new ArrayList<>();
            list.add(today);
            cycleRepo.saveDailyBudgets(list);
        }
        return dynamicLimit;
    }

    /**
     * Returns remaining budget for today (dynamic).
     * @return remaining amount or 0
     */
    public double getTodayRemaining() {
        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) return 0.0;

        double todayLimit = getTodayLimit();

        // Calculate how much was spent specifically today
        List<Transaction> allTx = transactionRepo.getTransactionsByCycle(cycle.getCycleId());
        double spentToday = allTx.stream()
                .filter(t -> t.getDate().equals(LocalDate.now()))
                .mapToDouble(Transaction::getAmount)
                .sum();

        return todayLimit - spentToday;
    }

    // ─────────────────────────────────────────
    // US#5 - Daily Rollover Management
    // ─────────────────────────────────────────

    /**
     * Applies rollover from yesterday to today's budget.
     */
    public void applyRollover() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate today = LocalDate.now();

        DailyBudget yesterdayBudget = cycleRepo.getDailyBudget(yesterday);
        DailyBudget todayBudget = cycleRepo.getDailyBudget(today);

        if (yesterdayBudget != null && todayBudget != null) {
            double leftover = yesterdayBudget.getRemainingAmount();
            todayBudget.applyRollover(leftover);

            List<DailyBudget> list = new ArrayList<>();
            list.add(todayBudget);
            cycleRepo.saveDailyBudgets(list);

            System.out.println("Rollover applied: " + leftover);
        }
    }

    // ─────────────────────────────────────────
    // US#6 - Budget Threshold Notification
    // ─────────────────────────────────────────

    /**
     * Checks if spending has reached 80% or 100% threshold.
     * @param cycle active budget cycle
     */
    private void checkNotification(BudgetCycle cycle) {
        double totalSpent = transactionRepo.getTotalSpent(cycle.getCycleId());
        double totalBudget = cycle.getTotalBudget();
        double percentage = (totalSpent / totalBudget) * 100;

        if (percentage >= 100) {
            Notification notif = new Notification(
                    UUID.randomUUID().toString(),
                    "Budget Exhausted! You have used 100% of your allowance.",
                    100, LocalDate.now()
            );
            notif.sendNotification();
        } else if (percentage >= 80) {
            Notification notif = new Notification(
                    UUID.randomUUID().toString(),
                    "Warning: You have used 80% of your allowance.",
                    80, LocalDate.now()
            );
            notif.sendNotification();
        }
    }

    // ─────────────────────────────────────────
    // US#8 - Edit or Delete Transaction
    // ─────────────────────────────────────────

    /**
     * Deletes a transaction and updates daily budget.
     * @param transactionId ID of transaction to delete
     * @param amount amount of deleted transaction
     */
    public void deleteTransaction(String transactionId, double amount) {
        transactionRepo.deleteTransaction(transactionId);

        // Restore amount to daily budget
        BudgetCycle cycle = getLatestCycle();
        if (cycle != null) {
            DailyBudget today = cycleRepo.getDailyBudget(LocalDate.now());
            if (today != null) {
                today.setRemainingAmount(today.getRemainingAmount() + amount);
                List<DailyBudget> list = new ArrayList<>();
                list.add(today);
                cycleRepo.saveDailyBudgets(list);
            }
        }
    }

    /**
     * Returns all transactions for the latest cycle.
     * @return list of transactions
     */
    public List<Transaction> getAllTransactions() {
        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) return new ArrayList<>();
        return transactionRepo.getTransactionsByCycle(cycle.getCycleId());
    }

    /**
     * Returns total amount spent in latest cycle.
     * @return total spent
     */
    public double getTotalSpent() {
        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) return 0.0;
        return transactionRepo.getTotalSpent(cycle.getCycleId());
    }

    /**
     * Returns remaining budget in latest cycle.
     * @return remaining budget
     */
    public double getRemainingBudget() {
        BudgetCycle cycle = getLatestCycle();
        if (cycle == null) return 0.0;
        return cycle.getTotalBudget() - getTotalSpent();
    }
}