package cl.losmaestros.api.usuarios;

import cl.losmaestros.api.auth.AuthDtos;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

// Todas las rutas de usuarios requieren el rol vigente ADMIN.
@RestController @RequestMapping("/api/v1/usuarios") @PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Administracion de cuentas y perfiles (ADMIN)")
public class UsuarioController {
    private final UsuarioService service;
    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping @Operation(summary = "Listar usuarios activos e inactivos (ADMIN)")
    public List<AuthDtos.UsuarioView> listar() { return service.listar(); }

    @GetMapping("/{id}") @Operation(summary = "Consultar un usuario sin contrasena (ADMIN)")
    public AuthDtos.UsuarioView obtener(@PathVariable UUID id) { return service.obtener(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary = "Crear un usuario y asignar su rol (ADMIN)")
    public AuthDtos.UsuarioView crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UsuarioDtos.Crear datos) {
        return service.crear(UUID.fromString(jwt.getSubject()), datos);
    }

    @PatchMapping("/{id}") @Operation(summary = "Editar parcialmente un usuario (ADMIN)",
        description = "Omite password para conservarla. No permite desactivar o degradar la cuenta propia ni retirar al ultimo ADMIN activo.")
    public AuthDtos.UsuarioView actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody UsuarioDtos.Cambios cambios) {
        return service.actualizar(UUID.fromString(jwt.getSubject()), id, cambios);
    }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary = "Dar de baja logica a un usuario (ADMIN)")
    public void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) { service.eliminar(UUID.fromString(jwt.getSubject()), id); }
}
