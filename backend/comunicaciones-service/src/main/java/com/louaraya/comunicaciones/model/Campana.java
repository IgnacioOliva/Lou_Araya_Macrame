package com.louaraya.comunicaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "campanas")
public class Campana {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description = "";

    private String category = "INTERIORES";
    private String startDate = "";
    private String endDate = "";
    private String status = "PUBLICADA";
    private String associatedProductIdsCsv = "";

    @Column(length = 500)
    private String promoPushMessage = "";

    private int pushSentCount;

    public Campana() {
    }

    public Campana(
        String id,
        String title,
        String description,
        String category,
        String startDate,
        String endDate,
        String status,
        String associatedProductIdsCsv,
        String promoPushMessage,
        int pushSentCount
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.associatedProductIdsCsv = associatedProductIdsCsv != null ? associatedProductIdsCsv : "";
        this.promoPushMessage = promoPushMessage != null ? promoPushMessage : "";
        this.pushSentCount = pushSentCount;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssociatedProductIdsCsv() { return associatedProductIdsCsv; }
    public void setAssociatedProductIdsCsv(String associatedProductIdsCsv) {
        this.associatedProductIdsCsv = associatedProductIdsCsv != null ? associatedProductIdsCsv : "";
    }

    public String getPromoPushMessage() { return promoPushMessage; }
    public void setPromoPushMessage(String promoPushMessage) {
        this.promoPushMessage = promoPushMessage != null ? promoPushMessage : "";
    }

    public int getPushSentCount() { return pushSentCount; }
    public void setPushSentCount(int pushSentCount) { this.pushSentCount = pushSentCount; }
}
