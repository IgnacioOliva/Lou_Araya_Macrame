package com.louaraya.catalogo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "favoritos")
public class Favorito {

    @Id
    private String id;
    private String profileId;
    private String productId;
    private long savedAt;

    public Favorito() {
    }

    public Favorito(String profileId, String productId, long savedAt) {
        this.id = buildId(profileId, productId);
        this.profileId = profileId;
        this.productId = productId;
        this.savedAt = savedAt;
    }

    public static String buildId(String profileId, String productId) {
        return profileId.toLowerCase() + "::" + productId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getProfileId() { return profileId; }
    public void setProfileId(String profileId) { this.profileId = profileId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public long getSavedAt() { return savedAt; }
    public void setSavedAt(long savedAt) { this.savedAt = savedAt; }
}
