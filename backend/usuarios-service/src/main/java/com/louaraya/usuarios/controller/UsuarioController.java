package com.louaraya.usuarios.controller;

import com.louaraya.usuarios.model.AuthDtos.ActualizarPerfilRequest;
import com.louaraya.usuarios.model.AuthDtos.LoginRequest;
import com.louaraya.usuarios.model.AuthDtos.RegistroRequest;
import com.louaraya.usuarios.model.UsuarioDto;
import com.louaraya.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios", description = "Registro, login y administración de perfiles")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar un nuevo usuario cliente")
    @PostMapping("/registro")
    public ResponseEntity<UsuarioDto> registrar(@RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(request));
    }

    @Operation(summary = "Iniciar sesión validando credenciales y rol")
    @PostMapping("/login")
    public UsuarioDto login(@RequestBody LoginRequest request) {
        return service.login(request);
    }

    @Operation(summary = "Buscar un usuario por correo electrónico")
    @GetMapping("/{email}")
    public ResponseEntity<UsuarioDto> buscarPorEmail(@PathVariable String email) {
        return service.buscarPorEmail(email)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar los datos del perfil de un usuario")
    @PutMapping("/{id}")
    public UsuarioDto actualizarPerfil(@PathVariable Long id, @RequestBody ActualizarPerfilRequest request) {
        return service.actualizarPerfil(id, request);
    }
}
