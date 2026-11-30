package cl.losmaestros.api.contacto;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

// Conserva los mensajes del formulario para su consulta administrativa.
@Entity @Table(name = "contactos")
public class Contacto {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(nullable = false, length = 100) private String nombre;
    @Column(nullable = false, length = 100) private String correo;
    @Column(nullable = false, length = 5000) private String mensaje;
    @Column(nullable = false) private Instant fecha;

    protected Contacto() {}
    public Contacto(String nombre, String correo, String mensaje) {
        this.nombre = nombre; this.correo = correo; this.mensaje = mensaje; this.fecha = Instant.now();
    }
    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getMensaje() { return mensaje; }
    public Instant getFecha() { return fecha; }
}
