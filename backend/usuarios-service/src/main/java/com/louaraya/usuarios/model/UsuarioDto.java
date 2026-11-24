package com.louaraya.usuarios.model;

public record UsuarioDto(
    Long id,
    String name,
    String email,
    String phone,
    String address,
    String role
) {
    public static UsuarioDto from(Usuario u) {
        return new UsuarioDto(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getAddress(), u.getRole());
    }
}
