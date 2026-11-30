package cl.losmaestros.api.contacto;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

// Recupera los mensajes mas recientes primero para la bandeja de administracion.
public interface ContactoRepository extends JpaRepository<Contacto, UUID> {
    List<Contacto> findAllByOrderByFechaDescIdDesc();
}
