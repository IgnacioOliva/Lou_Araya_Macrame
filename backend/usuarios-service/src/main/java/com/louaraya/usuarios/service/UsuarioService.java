package com.louaraya.usuarios.service;

import com.louaraya.usuarios.kafka.UsuarioEventProducer;
import com.louaraya.usuarios.model.AuthDtos.ActualizarPerfilRequest;
import com.louaraya.usuarios.model.AuthDtos.LoginRequest;
import com.louaraya.usuarios.model.AuthDtos.RegistroRequest;
import com.louaraya.usuarios.model.Usuario;
import com.louaraya.usuarios.model.UsuarioDto;
import com.louaraya.usuarios.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final UsuarioEventProducer eventProducer;

    public UsuarioService(UsuarioRepository repository, UsuarioEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    @PostConstruct
    public void asegurarCuentaAdmin() {
        String adminEmail = "admin@louaraya.cl";
        if (repository.findByEmailIgnoreCase(adminEmail).isPresent()) {
            return;
        }
        repository.save(new Usuario(
            "Lou Araya",
            adminEmail,
            "",
            sha256("Admin1234"),
            "",
            "ADMIN"
        ));
    }

    public UsuarioDto registrar(RegistroRequest request) {
        String email = normalizar(request.email());
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya está registrado");
        }
        Usuario guardado = repository.save(new Usuario(
            request.name() != null ? request.name().trim() : "",
            email,
            request.phone() != null ? request.phone().trim() : "",
            request.passwordHash(),
            request.address() != null ? request.address().trim() : "",
            "CLIENT"
        ));
        eventProducer.publicarRegistro(guardado);
        return UsuarioDto.from(guardado);
    }

    public UsuarioDto login(LoginRequest request) {
        String email = normalizar(request.email());
        Usuario usuario = repository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));

        if (!usuario.getPasswordHash().equals(request.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }

        String rolSolicitado = request.selectedRole() != null ? request.selectedRole() : "CLIENT";
        if ("ADMIN".equals(rolSolicitado) && !"ADMIN".equals(usuario.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esta cuenta no es de administrador.");
        }
        if (!"ADMIN".equals(rolSolicitado) && "ADMIN".equals(usuario.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Esta cuenta es de administrador. Entra con el botón Administrador."
            );
        }
        return UsuarioDto.from(usuario);
    }

    public Optional<UsuarioDto> buscarPorEmail(String email) {
        return repository.findByEmailIgnoreCase(normalizar(email)).map(UsuarioDto::from);
    }

    public UsuarioDto actualizarPerfil(Long id, ActualizarPerfilRequest request) {
        Usuario existente = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        String nuevoEmail = normalizar(request.email());
        repository.findByEmailIgnoreCase(nuevoEmail)
            .filter(otro -> !otro.getId().equals(id))
            .ifPresent(otro -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este correo ya está registrado");
            });

        existente.setName(request.name() != null ? request.name().trim() : existente.getName());
        existente.setEmail(nuevoEmail);
        existente.setPhone(request.phone() != null ? request.phone().trim() : "");
        if (request.address() != null) {
            existente.setAddress(request.address().trim());
        }
        return UsuarioDto.from(repository.save(existente));
    }

    private static String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo calcular SHA-256", e);
        }
    }
}
