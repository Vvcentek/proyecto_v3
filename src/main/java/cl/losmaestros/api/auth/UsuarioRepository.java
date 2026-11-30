package cl.losmaestros.api.auth;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);
    boolean existsByCorreoAndIdNot(String correo, UUID id);
    boolean existsByRun(String run);
    boolean existsByRunAndIdNot(String run, UUID id);
    List<Usuario> findAllByOrderByNombreAscApellidosAscIdAsc();

    // Un orden comun de bloqueo serializa los cambios de administradores concurrentes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.rol = :rol order by u.id")
    List<Usuario> bloquearPorRol(@Param("rol") Rol rol);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> bloquear(@Param("id") UUID id);
}
