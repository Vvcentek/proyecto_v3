package cl.losmaestros.api.contacto;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La confirmacion informa persistencia local del mensaje, sin prometer envio de correo.
@Service @Transactional
public class ContactoService {
    private final ContactoRepository contactos;
    public ContactoService(ContactoRepository contactos) { this.contactos = contactos; }

    public ContactoDtos.Confirmacion crear(ContactoDtos.Crear datos) {
        Contacto contacto = contactos.saveAndFlush(new Contacto(datos.nombre().trim(), datos.correo().trim().toLowerCase(Locale.ROOT), datos.mensaje().trim()));
        return new ContactoDtos.Confirmacion(contacto.getId(), "Tu mensaje ha sido guardado correctamente.");
    }

    @Transactional(readOnly = true)
    public List<ContactoDtos.View> listar() { return contactos.findAllByOrderByFechaDescIdDesc().stream().map(ContactoDtos.View::from).toList(); }
}
