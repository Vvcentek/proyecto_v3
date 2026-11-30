package cl.losmaestros.api.usuarios;

import cl.losmaestros.api.auth.*;
import cl.losmaestros.api.common.ApiException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Centraliza la administracion y conserva cuentas para no romper el historial de pedidos.
@Service @Transactional
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwords;
    private final EntityManager entities;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwords, EntityManager entities) {
        this.usuarios = usuarios; this.passwords = passwords; this.entities = entities;
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.UsuarioView> listar() {
        return usuarios.findAllByOrderByNombreAscApellidosAscIdAsc().stream().map(AuthDtos.UsuarioView::from).toList();
    }

    @Transactional(readOnly = true)
    public AuthDtos.UsuarioView obtener(UUID id) {
        return AuthDtos.UsuarioView.from(usuarios.findById(id).orElseThrow(() -> ApiException.notFound("Usuario no encontrado.")));
    }

    public AuthDtos.UsuarioView crear(UUID autorId, UsuarioDtos.Crear datos) {
        bloquearAdministradores(autorId);
        String correo = datos.correo().trim().toLowerCase(Locale.ROOT);
        String run = PerfilUsuario.normalizarRun(datos.run());
        validarDuplicados(correo, run, null);
        Usuario usuario = new Usuario(datos.nombre().trim(), datos.apellidos().trim(), correo, passwords.encode(datos.password()), datos.rol());
        usuario.actualizarDatos(usuario.getNombre(), usuario.getApellidos(), correo, datos.rol(), datos.activo() == null || datos.activo());
        usuario.actualizarPerfil(run, PerfilUsuario.textoOpcional(datos.region()), PerfilUsuario.textoOpcional(datos.comuna()), PerfilUsuario.textoOpcional(datos.direccion()));
        return AuthDtos.UsuarioView.from(usuarios.saveAndFlush(usuario));
    }

    public AuthDtos.UsuarioView actualizar(UUID autorId, UUID id, UsuarioDtos.Cambios cambios) {
        List<Usuario> administradores = bloquearAdministradores(autorId);
        Usuario usuario = bloquearUsuario(id);
        Rol rol = cambios.rol() == null ? usuario.getRol() : cambios.rol();
        boolean activo = cambios.activo() == null ? usuario.isActivo() : cambios.activo();
        protegerAdministradores(autorId, usuario, rol, activo, administradores);
        String correo = cambios.correo() == null ? usuario.getCorreo() : cambios.correo().trim().toLowerCase(Locale.ROOT);
        String run = cambios.run() == null ? usuario.getRun() : PerfilUsuario.normalizarRun(cambios.run());
        validarDuplicados(correo, run, id);
        usuario.actualizarDatos(cambios.nombre() == null ? usuario.getNombre() : cambios.nombre().trim(),
            cambios.apellidos() == null ? usuario.getApellidos() : cambios.apellidos().trim(), correo, rol, activo);
        usuario.actualizarPerfil(run,
            cambios.region() == null ? usuario.getRegion() : PerfilUsuario.textoOpcional(cambios.region()),
            cambios.comuna() == null ? usuario.getComuna() : PerfilUsuario.textoOpcional(cambios.comuna()),
            cambios.direccion() == null ? usuario.getDireccion() : PerfilUsuario.textoOpcional(cambios.direccion()));
        if (cambios.password() != null) usuario.cambiarPassword(passwords.encode(cambios.password()));
        usuarios.flush();
        return AuthDtos.UsuarioView.from(usuario);
    }

    public void eliminar(UUID autorId, UUID id) {
        List<Usuario> administradores = bloquearAdministradores(autorId);
        Usuario usuario = bloquearUsuario(id);
        protegerAdministradores(autorId, usuario, usuario.getRol(), false, administradores);
        usuario.desactivar();
    }

    private Usuario bloquearUsuario(UUID id) {
        return usuarios.bloquear(id).orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
    }

    private List<Usuario> bloquearAdministradores(UUID autorId) {
        List<Usuario> administradores = usuarios.bloquearPorRol(Rol.ADMIN);
        // Refresca el estado tras esperar un bloqueo adquirido por otra transaccion.
        administradores.forEach(u -> entities.refresh(u, LockModeType.PESSIMISTIC_WRITE));
        // Revalida al autor dentro del bloqueo si otra peticion acaba de retirarle permisos.
        if (administradores.stream().noneMatch(u -> u.getId().equals(autorId) && u.isActivo() && u.getRol() == Rol.ADMIN)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Necesitas una cuenta ADMIN activa para esta operacion.");
        }
        return administradores;
    }

    private void protegerAdministradores(UUID autorId, Usuario usuario, Rol rol, boolean activo, List<Usuario> administradores) {
        boolean pierdeAdministracion = usuario.getRol() == Rol.ADMIN && usuario.isActivo() && (rol != Rol.ADMIN || !activo);
        if (pierdeAdministracion && administradores.stream().filter(u -> u.isActivo() && u.getRol() == Rol.ADMIN).count() <= 1) {
            throw ApiException.conflict("Debe existir al menos un ADMIN activo.");
        }
        if (usuario.getId().equals(autorId) && (!activo || rol != Rol.ADMIN)) {
            throw ApiException.conflict("No puedes eliminar, desactivar ni degradar tu propia cuenta.");
        }
    }

    private void validarDuplicados(String correo, String run, UUID id) {
        boolean correoDuplicado = id == null ? usuarios.existsByCorreo(correo) : usuarios.existsByCorreoAndIdNot(correo, id);
        if (correoDuplicado) throw ApiException.conflict("Este correo ya esta registrado.");
        if (run != null && (id == null ? usuarios.existsByRun(run) : usuarios.existsByRunAndIdNot(run, id))) {
            throw ApiException.conflict("Este RUN ya esta registrado.");
        }
    }
}
