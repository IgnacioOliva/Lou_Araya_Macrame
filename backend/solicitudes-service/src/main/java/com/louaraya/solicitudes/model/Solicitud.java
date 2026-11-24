package com.louaraya.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitudes")
public class Solicitud {

    @Id
    private String id;

    private String profileId = "";
    private String productId;
    private String eventType = "";
    private String measurements = "";
    private String material = "";
    private String colors = "";
    private String requiredDate = "";

    @Column(length = 1000)
    private String notes = "";

    private String status = "PENDIENTE";
    private String clientName = "";
    private Double estimatedBudget;

    @Column(length = 1000)
    private String adminNotes = "";

    public Solicitud() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProfileId() { return profileId; }
    public void setProfileId(String profileId) { this.profileId = profileId != null ? profileId : ""; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType != null ? eventType : ""; }

    public String getMeasurements() { return measurements; }
    public void setMeasurements(String measurements) { this.measurements = measurements != null ? measurements : ""; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material != null ? material : ""; }

    public String getColors() { return colors; }
    public void setColors(String colors) { this.colors = colors != null ? colors : ""; }

    public String getRequiredDate() { return requiredDate; }
    public void setRequiredDate(String requiredDate) { this.requiredDate = requiredDate != null ? requiredDate : ""; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes != null ? notes : ""; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status != null ? status : "PENDIENTE"; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName != null ? clientName : ""; }

    public Double getEstimatedBudget() { return estimatedBudget; }
    public void setEstimatedBudget(Double estimatedBudget) { this.estimatedBudget = estimatedBudget; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes != null ? adminNotes : ""; }
}
