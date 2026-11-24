package com.louaraya.usuarios.model;

public record AuthDtos() {
    public record RegistroRequest(
        String name,
        String email,
        String phone,
        String passwordHash,
        String address
    ) {}

    public record LoginRequest(
        String email,
        String passwordHash,
        String selectedRole
    ) {}

    public record ActualizarPerfilRequest(
        String name,
        String email,
        String phone,
        String address
    ) {}
}
