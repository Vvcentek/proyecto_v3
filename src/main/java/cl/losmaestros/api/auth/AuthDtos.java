package cl.losmaestros.api.auth;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}
    public record Registro(
        @NotBlank @Size(max = 50) String nombre,
        @NotBlank @Size(max = 100) String apellidos,
        @NotBlank @Email @Size(max = 100) String correo,
        @NotBlank @ContrasenaValida @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) String password,
        @Size(max = 20) String run,
        @Size(max = 100) String region,
        @Size(max = 100) String comuna,
        @Size(max = 300) String direccion
    ) {
        // Conserva el constructor anterior para registros sin perfil adicional.
        public Registro(String nombre, String apellidos, String correo, String password) {
            this(nombre, apellidos, correo, password, null, null, null, null);
        }
    }
    public record Login(@NotBlank @Email @Size(max = 100) String correo, @NotBlank @Size(max = 72) String password) {}
    public record UsuarioView(UUID id, String nombre, String apellidos, String correo, Rol rol, boolean activo,
            String run, String region, String comuna, String direccion) {
        public UsuarioView(UUID id, String nombre, String apellidos, String correo, Rol rol) {
            this(id, nombre, apellidos, correo, rol, true, null, null, null, null);
        }
        public static UsuarioView from(Usuario u) {
            return new UsuarioView(u.getId(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getRol(),
                u.isActivo(), u.getRun(), u.getRegion(), u.getComuna(), u.getDireccion());
        }
    }
    public record TokenResponse(String token, String tipo, long expiresIn, UsuarioView usuario) {}
}
