package model;

import rules.CgpaRule;
import rules.EligibilityRule;
import rules.FamilyIncomeRule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The main entity of the system (the one with full CRUD).
 * It keeps its own list of eligibility rules (OCP): a new rule can be added
 * with addRule() without changing this class or the EligibilityChecker.
 */
public class Scholarship {
    private int id;
    private String title;
    private double amount;
    private double minCgpa;
    private double maxFamilyIncome;
    private LocalDate deadline;
    private double totalFund;
    private double amountAwarded;
    private final List<EligibilityRule> rules = new ArrayList<>();

    public Scholarship(String title, double amount, double minCgpa,
                       double maxFamilyIncome, LocalDate deadline, double totalFund) {
        this.title = title;
        this.amount = amount;
        this.minCgpa = minCgpa;
        this.maxFamilyIncome = maxFamilyIncome;
        this.deadline = deadline;
        this.totalFund = totalFund;
        // The two rules from Assignment 1. Their limits are read from this scholarship.
        rules.add(new CgpaRule());
        rules.add(new FamilyIncomeRule());
    }

    public boolean isOpen(LocalDate today) {
        return !today.isAfter(deadline);
    }

    public double getRemainingFund() {
        return totalFund - amountAwarded;
    }

    public void addAward(double value) {
        amountAwarded += value;
    }

    public void addRule(EligibilityRule rule) {
        rules.add(rule);
    }

    public List<EligibilityRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }
    public String getTitle()             { return title; }
    public double getAmount()            { return amount; }
    public double getMinCgpa()           { return minCgpa; }
    public double getMaxFamilyIncome()   { return maxFamilyIncome; }
    public LocalDate getDeadline()       { return deadline; }
    public double getTotalFund()         { return totalFund; }
    public double getAmountAwarded()     { return amountAwarded; }

    /** Used by the Update operation. */
    public void update(String title, double amount, double minCgpa,
                       double maxFamilyIncome, LocalDate deadline, double totalFund) {
        this.title = title;
        this.amount = amount;
        this.minCgpa = minCgpa;
        this.maxFamilyIncome = maxFamilyIncome;
        this.deadline = deadline;
        this.totalFund = totalFund;
    }

    @Override
    public String toString() {
        return title;   // so it looks fine inside a combo box
    }
}
