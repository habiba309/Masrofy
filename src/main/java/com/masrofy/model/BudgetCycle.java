package com.masrofy.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Manages the overall timeframe and financial settings for a specific period.
 * Stores the total allowance, start date, end date.
 * @author Team Coders
 * @version 1.0
 */
public class BudgetCycle {

    private String cycleId;
    private double totalBudget;
    private LocalDate startDate;
    private LocalDate endDate;

    /**
     * Calculates the daily budget limit based on total budget and duration.
     * Referenced in SDS Sequence Diagram US#1 and US#3.
     * @return daily limit amount
     */
    public double calculateDailyLimit() {
        long days = getDurationDays();
        if (days <= 0) return 0;
        return totalBudget / days;
    }

     /**
     * Constructor to create a new BudgetCycle.
     * @param cycleId unique identifier
     * @param totalBudget total budget amount
     * @param startDate cycle start date
     * @param endDate cycle end date
     */
    public BudgetCycle(String cycleId, double totalBudget,
                       LocalDate startDate, LocalDate endDate) {
        this.cycleId = cycleId;
        this.totalBudget = totalBudget;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Returns the number of days in this budget cycle.
     * Represents the durationDays field in SDS Class Diagram.
     * @return number of days
     */
    public long getDurationDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
     /**
     * Updates the remaining budget tracking after a spend event.
     * Referenced in SDS Class Diagram and Sequence Diagrams (US#2, US#5, US#6, US#8).
     * @param totalSpent total amount spent so far in this cycle
     */
    public void updateRemainingBudget(double totalSpent) {
        double remaining = totalBudget - totalSpent;
        System.out.println("BudgetCycle: remaining budget = " + remaining);
    }


    /**
     * Returns remaining days from today until end date.
     * @return remaining days
     */
    public long getRemainingDays() {
        LocalDate today = LocalDate.now();
        if (today.isAfter(endDate)) return 0;
        return ChronoUnit.DAYS.between(today, endDate) + 1;
    }

    // Getters
     public double getTotalBudget()    { return totalBudget; }
     public String getCycleId()        { return cycleId; }
     public LocalDate getEndDate()     { return endDate; }
     public LocalDate getStartDate()   { return startDate; }
   

    // Setters
     public void setEndDate(LocalDate endDate)      { this.endDate = endDate; }
     public void setTotalBudget(double totalBudget) { this.totalBudget = totalBudget; }
     public void setStartDate(LocalDate startDate)  { this.startDate = startDate; }
    

    @Override
    public String toString() {
        return "BudgetCycle{total=" + totalBudget +
                ", from=" + startDate + ", to=" + endDate + "}";
    }
}