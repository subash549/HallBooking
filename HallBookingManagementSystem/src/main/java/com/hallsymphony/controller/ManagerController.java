package com.hallsymphony.controller;

import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.user.Scheduler;
import com.hallsymphony.service.IssueService;
import com.hallsymphony.service.ReportService;
import com.hallsymphony.service.UserService;

import java.util.List;
import java.util.Map;

public class ManagerController {

    private ReportService reportService;
    private IssueService issueService;
    private UserService userService;

    public ManagerController() {
        this.reportService = new ReportService();
        this.issueService = new IssueService();
        this.userService = new UserService();
    }

    // Sales Dashboard
    public double getWeeklySales() {
        return reportService.calculateWeeklySales();
    }

    public double getMonthlySales() {
        return reportService.calculateMonthlySales();
    }

    public double getYearlySales() {
        return reportService.calculateYearlySales();
    }

    public Map<String, Double> getSalesByHallType(String period) {
        return reportService.getSalesByHallType(period);
    }

    public int getTotalBookingsCount(String period) {
        return reportService.getTotalBookingsCount(period);
    }

    public double getAverageBookingValue(String period) {
        return reportService.getAverageBookingValue(period);
    }

    // Issue Management
    public List<Issue> getAllIssues() {
        return issueService.getAllIssues();
    }

    public List<Issue> getIssuesByStatus(String status) {
        return issueService.getIssuesByStatus(status);
    }

    public boolean assignIssueToScheduler(String issueId, String schedulerId) {
        return issueService.assignIssueToScheduler(issueId, schedulerId);
    }

    public boolean updateIssueStatus(String issueId, String newStatus) {
        return issueService.updateIssueStatus(issueId, newStatus);
    }

    public List<Scheduler> getAllSchedulers() {
        return userService.getAllSchedulers();
    }
}