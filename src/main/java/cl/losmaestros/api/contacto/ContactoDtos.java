package cl.losmaestros.api.contacto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

// Separa el formulario publico del mensaje persistido y de su confirmacion.
public final class ContactoDtos {
    private ContactoDtos() {}

    // Solo admite los datos que envia el formulario de contacto.
    @Schema(name = "ContactoCrear")
    public record Crear(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email @Size(max = 100) String correo,
        @NotBlank @Size(max = 5000) String mensaje
    ) {}

    // La bandeja ADMIN incluye identificador y fecha generados por el servidor.
    @Schema(name = "ContactoView")
    public record View(UUID id, String nombre, String correo, String mensaje, Instant fecha) {
        public static View from(Contacto contacto) {
            return new View(contacto.getId(), contacto.getNombre(), contacto.getCorreo(), contacto.getMensaje(), contacto.getFecha());
        }
    }

    // Confirma el guardado sin publicar datos personales en la respuesta publica.
    @Schema(name = "ContactoConfirmacion")
    public record Confirmacion(UUID id, String mensaje) {}
}
