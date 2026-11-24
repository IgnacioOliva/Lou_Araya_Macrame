package com.louaraya.usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone = "";

    @Column(nullable = false)
    private String passwordHash;

    private String address = "";

    @Column(nullable = false)
    private String role = "CLIENT";

    public Usuario() {
    }

    public Usuario(String name, String email, String phone, String passwordHash, String address, String role) {
        this.name = name;
        this.email = email;
        this.phone = phone != null ? phone : "";
        this.passwordHash = passwordHash;
        this.address = address != null ? address : "";
        this.role = role != null ? role : "CLIENT";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone != null ? phone : ""; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address != null ? address : ""; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role != null ? role : "CLIENT"; }
}
