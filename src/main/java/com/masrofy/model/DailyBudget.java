package com.masrofy.model;

import java.time.LocalDate;

/**
 * Manages daily financial calculations within a budget cycle.
 * Handles rollover logic and safe daily limit computation.
 * @author Team Coders
 * @version 1.0
 */
public class DailyBudget {

    private LocalDate date;
    private double safeDailyLimit;
    private double remainingAmount;
    private double rolloverAmount;
    private String cycleId;

    /**
     * Constructor for DailyBudget.
     * @param date the date of this daily budget
     * @param safeDailyLimit the safe spending limit for the day
     * @param remainingAmount amount remaining after spending
     * @param rolloverAmount amount rolled over from previous day
     * @param cycleId associated budget cycle ID
     */
    public DailyBudget(LocalDate date, double safeDailyLimit,
                       double remainingAmount, double rolloverAmount,
                       String cycleId) {
        this.date = date;
        this.safeDailyLimit = safeDailyLimit;
        this.remainingAmount = remainingAmount;
        this.rolloverAmount = rolloverAmount;
        this.cycleId = cycleId;
    }

    /**
     * Updates the daily spending limit to a new value.
     * Referenced in SDS Sequence Diagrams (US#1, US#2, US#3, US#5, US#6, US#8).
     * @param newLimit the new limit value to set
     */
    public void updateLimit(double newLimit) {
        this.safeDailyLimit = newLimit;
    }

    /**
     * Applies rollover amount from previous day to current limit.
     * Referenced in SDS Sequence Diagram (US#5).
     * @param previousRemaining remaining amount from yesterday
     */
    public void applyRollover(double previousRemaining) {
        this.rolloverAmount = previousRemaining;
        this.safeDailyLimit += previousRemaining;
    }

    // Getters
    public LocalDate getDate()         { return date; }
    public double getSafeDailyLimit()  { return safeDailyLimit; }
    public double getRemainingAmount() { return remainingAmount; }
    public double getRolloverAmount()  { return rolloverAmount; }
    public String getCycleId()         { return cycleId; }

    // Setters
    public void setSafeDailyLimit(double safeDailyLimit) {
        this.safeDailyLimit = safeDailyLimit;
    }
    public void setRemainingAmount(double remainingAmount) {
        this.remainingAmount = remainingAmount;
    }
    public void setRolloverAmount(double rolloverAmount) {
        this.rolloverAmount = rolloverAmount;
    }

    @Override
    public String toString() {
        return "DailyBudget{date=" + date +
                ", limit=" + safeDailyLimit +
                ", remaining=" + remainingAmount + "}";
    }
}