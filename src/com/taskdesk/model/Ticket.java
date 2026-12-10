
package com.taskdesk.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Ticket {

    // Fields
    private int id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private LocalDateTime createdAt;
    private Agent assignedAgent;
    private BigDecimal estimatedCost;

    // Constructor
    public Ticket(int id, String title, String description,
                  String status, String priority,
                  LocalDateTime createdAt, Agent assignedAgent) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.assignedAgent = assignedAgent;
        this.estimatedCost = BigDecimal.ZERO;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Agent getAssignedAgent() {
        return assignedAgent;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setAssignedAgent(Agent assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }
}
