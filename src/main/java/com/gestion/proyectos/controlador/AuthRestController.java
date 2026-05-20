package com.gestion.proyectos.controlador;

import com.gestion.proyectos.dto.ErrorResponse;
import com.gestion.proyectos.dto.RegistroRequest;
import com.gestion.proyectos.dto.RegistroResponse;
import com.gestion.proyectos.modelo.Cliente;
import com.gestion.proyectos.repositorio.ClienteRepositorio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * API REST pública para registro de nuevos usuarios.
 * No requiere autenticación (permitAll en SecurityConfig).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final ClienteRepositorio clienteRepositorio;
    private final PasswordEncoder passwordEncoder;

    public AuthRestController(ClienteRepositorio clienteRepositorio,
                               PasswordEncoder passwordEncoder) {
        this.clienteRepositorio = clienteRepositorio;
        this.passwordEncoder = passwordEncoder;
    }

    /** Health-check */
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("estado", "ok", "servicio", "auth");
    }

    /**
     * Registro público: guarda el cliente con contraseña BCrypt y rol USER.
     * Retorna 409 si el correo ya está registrado.
     */
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequest request) {
        String correo = request.getCorreo().trim().toLowerCase();

        if (clienteRepositorio.findByCorreo(correo).isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse("Ya existe una cuenta con ese correo electrónico."));
        }

        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre().trim());
        cliente.setCorreo(correo);
        cliente.setPassword(passwordEncoder.encode(request.getPassword()));
        cliente.setTelefono(request.getTelefono() != null ? request.getTelefono().trim() : "");
        cliente.setDireccion(request.getDireccion() != null ? request.getDireccion().trim() : "");
        cliente.setRol("USER");
        cliente.setFechaRegistro(LocalDateTime.now());
        cliente.setBloqueado(false);

        Cliente guardado = clienteRepositorio.save(cliente);

        return ResponseEntity.status(HttpStatus.CREATED).body(new RegistroResponse(
                guardado.getId(),
                guardado.getCorreo(),
                guardado.getNombre(),
                "Registro exitoso. Ya puedes iniciar sesión."));
    }
}
