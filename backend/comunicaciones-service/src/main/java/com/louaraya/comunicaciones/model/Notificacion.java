package com.louaraya.comunicaciones.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "notificaciones")
public class Notificacion {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String message = "";

    private String type = "PROMOCION";
    private String timestamp = "Ahora";

    @JsonProperty("isRead")
    private boolean read;

    private String targetRole = "CLIENTE";
    private String relatedEntityId;

    public Notificacion() {
    }

    public Notificacion(
        String id,
        String title,
        String message,
        String type,
        String timestamp,
        boolean read,
        String targetRole,
        String relatedEntityId
    ) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
        this.read = read;
        this.targetRole = targetRole;
        this.relatedEntityId = relatedEntityId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    @JsonProperty("isRead")
    public boolean isRead() { return read; }
    @JsonProperty("isRead")
    public void setRead(boolean read) { this.read = read; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(String relatedEntityId) { this.relatedEntityId = relatedEntityId; }
}
