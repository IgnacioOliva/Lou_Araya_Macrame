package com.louaraya.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description = "";

    private String category = "INTERIORES";
    private int priceClp;
    private int widthCm;
    private int heightCm;
    private String materials = "";
    private String availability = "DISPONIBLE";
    private String qrCode = "";
    private String collectionName = "";
    private int yarnColor;
    private int backgroundColor;
    private String imagePath = "";

    public Producto() {
    }

    public Producto(
        String id,
        String name,
        String description,
        String category,
        int priceClp,
        int widthCm,
        int heightCm,
        String materials,
        String availability,
        String qrCode,
        String collectionName,
        int yarnColor,
        int backgroundColor,
        String imagePath
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.priceClp = priceClp;
        this.widthCm = widthCm;
        this.heightCm = heightCm;
        this.materials = materials;
        this.availability = availability;
        this.qrCode = qrCode;
        this.collectionName = collectionName;
        this.yarnColor = yarnColor;
        this.backgroundColor = backgroundColor;
        this.imagePath = imagePath != null ? imagePath : "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getPriceClp() { return priceClp; }
    public void setPriceClp(int priceClp) { this.priceClp = priceClp; }

    public int getWidthCm() { return widthCm; }
    public void setWidthCm(int widthCm) { this.widthCm = widthCm; }

    public int getHeightCm() { return heightCm; }
    public void setHeightCm(int heightCm) { this.heightCm = heightCm; }

    public String getMaterials() { return materials; }
    public void setMaterials(String materials) { this.materials = materials; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public String getCollectionName() { return collectionName; }
    public void setCollectionName(String collectionName) { this.collectionName = collectionName; }

    public int getYarnColor() { return yarnColor; }
    public void setYarnColor(int yarnColor) { this.yarnColor = yarnColor; }

    public int getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(int backgroundColor) { this.backgroundColor = backgroundColor; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath != null ? imagePath : ""; }
}
