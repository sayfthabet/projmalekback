package com.demo.demo.entities;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name="portfolio_history")
@EntityListeners(AuditingEntityListener.class)
public class PortfolioHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "portfolio_id")
    private Portefeuille portfolio;
    
    @Enumerated(EnumType.STRING)
    private HistoryAction action;
    
    private String description;
    private String details;
    
    @ManyToOne
    @JoinColumn(name = "performed_by")
    private UserEntity performedBy;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // Additional fields for tracking changes
    private String oldValue;
    private String newValue;
    private String fieldName;
    
    public enum HistoryAction {
        CREATED,
        UPDATED,
        DELETED,
        FUNDS_ADDED,
        FUNDS_WITHDRAWN,
        TRANSFER_SENT,
        TRANSFER_RECEIVED,
        RISK_UPDATED,
        MEMBER_ADDED,
        MEMBER_REMOVED,
        SIMULATION_LINKED,
        SIMULATION_UNLINKED,
        PERFORMANCE_UPDATED
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Portefeuille getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(Portefeuille portfolio) {
        this.portfolio = portfolio;
    }

    public HistoryAction getAction() {
        return action;
    }

    public void setAction(HistoryAction action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public UserEntity getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(UserEntity performedBy) {
        this.performedBy = performedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
}
