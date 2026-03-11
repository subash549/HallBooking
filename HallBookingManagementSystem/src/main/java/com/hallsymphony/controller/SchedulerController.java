package com.hallsymphony.controller;

import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.issue.Issue;
import com.hallsymphony.model.issue.MaintenanceTask;
import com.hallsymphony.service.HallService;
import com.hallsymphony.service.IssueService;

import java.util.List;

public class SchedulerController {

    private HallService hallService;
    private IssueService issueService;

    public SchedulerController() {
        this.hallService = new HallService();
        this.issueService = new IssueService();
    }

    // Hall Management
    public List<Hall> getAllHalls() {
        return hallService.getAllHalls();
    }

    public boolean addHall(String hallName, String hallType, int capacity, double ratePerHour) {
        return hallService.addHall(hallName, hallType, capacity, ratePerHour);
    }

    public boolean updateHall(Hall hall) {
        return hallService.updateHall(hall);
    }

    public boolean deleteHall(String hallId) {
        return hallService.deleteHall(hallId);
    }

    public Hall getHallById(String hallId) {
        return hallService.getHallById(hallId);
    }

    public List<Hall> filterHallsByType(String hallType) {
        return hallService.filterHallsByType(hallType);
    }

    public List<Hall> filterHallsByStatus(String status) {
        return hallService.filterHallsByStatus(status);
    }

    // Maintenance
    public MaintenanceTask createMaintenanceTask(String issueId, String schedulerId,
                                                 String startDateTime, String endDateTime, String remarks) {
        return issueService.createMaintenanceTask(issueId, schedulerId, startDateTime, endDateTime, remarks);
    }

    public List<MaintenanceTask> getAllMaintenanceTasks() {
        return issueService.getAllMaintenanceTasks();
    }

    public boolean updateMaintenanceTaskStatus(String taskId, String newStatus) {
        return issueService.updateMaintenanceTaskStatus(taskId, newStatus);
    }

    public List<Issue> getIssuesForMaintenance() {
        return issueService.getIssuesByStatus("OPEN");
    }
}