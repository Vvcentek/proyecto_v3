package cl.losmaestros.api.usuarios;

import cl.losmaestros.api.auth.ContrasenaValida;
import cl.losmaestros.api.auth.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

// Contratos exclusivos de ADMIN: el registro publico nunca acepta rol ni activo.
public final class UsuarioDtos {
    private UsuarioDtos() {}

    // El alta requiere identidad, contrasena y rol; activo omitido toma el valor true.
    @Schema(name = "UsuarioCrear")
    public record Crear(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @NotBlank @ContrasenaValida @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password,
        @NotNull Rol rol,
        Boolean activo,
        @Size(max = 20) String run,
        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 300) String direccion
    ) {}

    // En PATCH null u omision conservan el valor; password vacio debe omitirse.
    @Schema(name = "UsuarioCambios")
    public record Cambios(
        @Pattern(regexp = "(?s).*\\S.*", message = "No puede quedar en blanco.") @Size(max = 50) String nombre,
        @Pattern(regexp = "(?s).*\\S.*", message = "No puede quedar en blanco.") @Size(max = 100) String apellidos,
        @Pattern(regexp = "(?s).*\\S.*", message = "No puede quedar en blanco.") @Email @Size(max = 100) String correo,
        @ContrasenaValida @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password,
        Rol rol,
        Boolean activo,
        @Size(max = 20) String run,
        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 300) String direccion
    ) {}
}
