package cl.losmaestros.api.contacto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Recibe consultas publicas y restringe su lectura al personal ADMIN.
@RestController @RequestMapping("/api/v1/contacto") @Tag(name = "Contacto")
public class ContactoController {
    private final ContactoService service;
    public ContactoController(ContactoService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) @SecurityRequirements
    @Operation(summary = "Guardar un mensaje de contacto", description = "Formulario publico. Persiste el mensaje y confirma que fue guardado.")
    public ContactoDtos.Confirmacion crear(@Valid @RequestBody ContactoDtos.Crear datos) { return service.crear(datos); }

    @GetMapping @PreAuthorize("hasRole('ADMIN')") @Operation(summary = "Listar mensajes de contacto (ADMIN)")
    public List<ContactoDtos.View> listar() { return service.listar(); }
}
