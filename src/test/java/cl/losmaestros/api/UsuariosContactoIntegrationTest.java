package cl.losmaestros.api;

import cl.losmaestros.api.auth.*;
import cl.losmaestros.api.contacto.ContactoRepository;
import cl.losmaestros.api.pedidos.*;
import cl.losmaestros.api.productos.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Verifica el contrato React con JWT reales y persistencia, sin sustituir la seguridad.
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UsuariosContactoIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired ContactoRepository contactos;
    @Autowired PedidoRepository pedidos;
    @Autowired ProductoRepository productos;
    @Autowired PasswordEncoder passwords;
    @Autowired JwtEncoder encoder;
    String hash, admin, cliente, vendedor;
    UUID adminId, clienteId;

    @BeforeAll void prepararHash() { hash = passwords.encode("Prueba123!"); }

    @BeforeEach void preparar() {
        contactos.deleteAll(); pedidos.deleteAll(); productos.deleteAll(); usuarios.deleteAll();
        Usuario administrador = crearUsuario("admin@gmail.com", Rol.ADMIN);
        Usuario comprador = crearUsuario("cliente@gmail.com", Rol.CLIENTE);
        Usuario empleado = crearUsuario("vendedor@gmail.com", Rol.VENDEDOR);
        adminId = administrador.getId(); clienteId = comprador.getId();
        admin = token(administrador, Rol.ADMIN); cliente = token(comprador, Rol.CLIENTE); vendedor = token(empleado, Rol.VENDEDOR);
    }

    Usuario crearUsuario(String correo, Rol rol) {
        return usuarios.saveAndFlush(new Usuario("Nombre", "Prueba", correo, hash, rol));
    }

    String token(Usuario usuario, Rol rolDeclarado) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("ferreteria-los-maestros").subject(usuario.getId().toString())
            .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(3600)).claim("rol", rolDeclarado.name()).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }

    MockHttpServletRequestBuilder bearer(MockHttpServletRequestBuilder request, String token) { return request.header("Authorization", "Bearer " + token); }
    JsonNode body(MvcResult result) throws Exception { return json.readTree(result.getResponse().getContentAsString()); }
    String datosUsuario(String correo) throws Exception {
        return json.writeValueAsString(Map.of("nombre", "Ana", "apellidos", "Prueba", "correo", correo,
            "password", "Segura123!", "rol", "VENDEDOR", "activo", true));
    }
    ResultActions modificar(UUID id, String cambios) throws Exception {
        return mvc.perform(bearer(patch("/api/v1/usuarios/" + id), admin).contentType(MediaType.APPLICATION_JSON).content(cambios));
    }
    ResultActions autenticar(String correo, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("correo", correo, "password", password))));
    }

    @Test void adminPuedeCrearListarConsultarEditarYDarBajaLogica() throws Exception {
        ObjectNode datos = (ObjectNode) json.readTree(datosUsuario("ANA@gmail.com"));
        datos.put("run", "12.345.678-5").put("region", "Metropolitana").put("comuna", "Santiago").put("direccion", "Calle Uno 123");
        JsonNode creado = body(mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("VENDEDOR")).andExpect(jsonPath("$.activo").value(true))
            .andExpect(jsonPath("$.run").value("123456785")).andExpect(jsonPath("$.correo").value("ana@gmail.com"))
            .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn());
        UUID id = UUID.fromString(creado.get("id").asText());
        String hashAnterior = usuarios.findById(id).orElseThrow().getPasswordHash();
        assertThat(hashAnterior).startsWith("$2");
        assertThat(passwords.matches("Segura123!", hashAnterior)).isTrue();
        mvc.perform(bearer(get("/api/v1/usuarios"), admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4))
            .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
        mvc.perform(bearer(get("/api/v1/usuarios/" + id), admin)).andExpect(status().isOk()).andExpect(jsonPath("$.direccion").value("Calle Uno 123"));
        modificar(id, "{\"nombre\":\"Anita\",\"region\":\"Valparaiso\",\"rol\":\"CLIENTE\"}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Anita")).andExpect(jsonPath("$.rol").value("CLIENTE"))
            .andExpect(jsonPath("$.region").value("Valparaiso")).andExpect(jsonPath("$.comuna").value("Santiago"))
            .andExpect(jsonPath("$.run").value("123456785")).andExpect(jsonPath("$.passwordHash").doesNotExist());
        assertThat(usuarios.findById(id).orElseThrow().getPasswordHash()).isEqualTo(hashAnterior);
        mvc.perform(bearer(delete("/api/v1/usuarios/" + id), admin)).andExpect(status().isNoContent()).andExpect(content().string(""));
        assertThat(usuarios.findById(id).orElseThrow().isActivo()).isFalse();
        mvc.perform(bearer(get("/api/v1/usuarios/" + id), admin)).andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
        mvc.perform(bearer(get("/api/v1/usuarios"), admin)).andExpect(jsonPath("$.length()").value(4));
        mvc.perform(bearer(delete("/api/v1/usuarios/" + id), admin)).andExpect(status().isNoContent());
    }

    @Test void crearAceptaActivoFalseYPorDefectoTrue() throws Exception {
        ObjectNode datos = (ObjectNode) json.readTree(datosUsuario("inactivo@gmail.com"));
        datos.put("activo", false).put("rol", "ADMIN");
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.activo").value(false)).andExpect(jsonPath("$.rol").value("ADMIN"));
        autenticar("inactivo@gmail.com", "Segura123!").andExpect(status().isUnauthorized());
        datos.put("correo", "activo@gmail.com"); datos.remove("activo");
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString()))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.activo").value(true));
    }

    @ParameterizedTest @ValueSource(strings = {"CLIENTE", "VENDEDOR"})
    void soloAdminPuedeUsarTodosLosEndpointsDeUsuarios(String rol) throws Exception {
        String jwt = rol.equals("CLIENTE") ? cliente : vendedor;
        List<MockHttpServletRequestBuilder> requests = List.of(get("/api/v1/usuarios"), get("/api/v1/usuarios/" + clienteId),
            post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(datosUsuario("nuevo@gmail.com")),
            patch("/api/v1/usuarios/" + clienteId).contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"ADMIN\"}"), delete("/api/v1/usuarios/" + clienteId));
        for (var request : requests) mvc.perform(bearer(request, jwt)).andExpect(status().isForbidden());
        assertThat(usuarios.count()).isEqualTo(3);
        assertThat(usuarios.findById(clienteId).orElseThrow().getRol()).isEqualTo(Rol.CLIENTE);
    }

    @Test void usuariosSinJwtResponde401EnTodosLosMetodos() throws Exception {
        List<MockHttpServletRequestBuilder> requests = List.of(get("/api/v1/usuarios"), get("/api/v1/usuarios/" + clienteId),
            post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).content(datosUsuario("nuevo@gmail.com")),
            patch("/api/v1/usuarios/" + clienteId).contentType(MediaType.APPLICATION_JSON).content("{}"), delete("/api/v1/usuarios/" + clienteId));
        for (var request : requests) mvc.perform(request).andExpect(status().isUnauthorized());
    }

    @Test void usuarioAusenteResponde404YUuidInvalido400() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(bearer(get("/api/v1/usuarios/" + id), admin)).andExpect(status().isNotFound());
        modificar(id, "{}").andExpect(status().isNotFound());
        mvc.perform(bearer(delete("/api/v1/usuarios/" + id), admin)).andExpect(status().isNotFound());
        mvc.perform(bearer(get("/api/v1/usuarios/invalido"), admin)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest @ValueSource(strings = {"{\"rol\":\"SUPERADMIN\"}", "{\"rol\":\"admin\"}", "{\"rol\":0}", "{\"nombre\":\" \"}", "{\"correo\":\"mal\"}", "{\"passwordHash\":\"inyectado\"}"})
    void edicionRechazaCamposInvalidosYSinEscalado(String datos) throws Exception {
        modificar(clienteId, datos).andExpect(status().isBadRequest());
        assertThat(usuarios.findById(clienteId).orElseThrow().getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(usuarios.findById(clienteId).orElseThrow().getPasswordHash()).isEqualTo(hash);
    }

    @Test void registroPublicoNoAceptaRolNiActivoInclusoConPerfil() throws Exception {
        ObjectNode datos = json.createObjectNode().put("nombre", "Ana").put("apellidos", "Prueba").put("correo", "perfil@gmail.com")
            .put("password", "Segura123!").put("run", "12.345.678-5").put("rol", "ADMIN");
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isBadRequest());
        datos.remove("rol"); datos.put("activo", true);
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isBadRequest());
        assertThat(usuarios.findByCorreo("perfil@gmail.com")).isEmpty();
    }

    @Test void jwtNoPuedeEscalarConSuClaimYLaDegradacionRetiraPermisosInmediatamente() throws Exception {
        Usuario comprador = usuarios.findById(clienteId).orElseThrow();
        mvc.perform(bearer(get("/api/v1/usuarios"), token(comprador, Rol.ADMIN))).andExpect(status().isForbidden());
        Usuario segundo = crearUsuario("segundo@gmail.com", Rol.ADMIN);
        String jwtAnterior = token(segundo, Rol.ADMIN);
        modificar(segundo.getId(), "{\"rol\":\"CLIENTE\"}").andExpect(status().isOk());
        mvc.perform(bearer(get("/api/v1/usuarios"), jwtAnterior)).andExpect(status().isForbidden());
        mvc.perform(bearer(post("/api/v1/productos"), jwtAnterior).contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Martillo\",\"categoria\":\"Herramientas\",\"precio\":8990,\"stock\":1}"))
            .andExpect(status().isForbidden());
        mvc.perform(bearer(get("/api/v1/auth/me"), jwtAnterior)).andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test void noPermiteAutobajaDesactivacionNiDegradacionAunqueExistaOtroAdmin() throws Exception {
        crearUsuario("segundo@gmail.com", Rol.ADMIN);
        mvc.perform(bearer(delete("/api/v1/usuarios/" + adminId), admin)).andExpect(status().isConflict());
        for (String cambios : List.of("{\"activo\":false}", "{\"rol\":\"CLIENTE\"}", "{\"rol\":\"VENDEDOR\"}")) {
            modificar(adminId, cambios).andExpect(status().isConflict());
        }
        modificar(adminId, "{\"nombre\":\"Administrador\",\"rol\":\"ADMIN\",\"activo\":true}")
            .andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Administrador"));
        assertThat(usuarios.findById(adminId).orElseThrow().isActivo()).isTrue();
    }

    @Test void conservaElUltimoAdminActivoAunqueExistanAdministradoresInactivos() throws Exception {
        Usuario segundo = crearUsuario("segundo@gmail.com", Rol.ADMIN);
        modificar(segundo.getId(), "{\"activo\":false}").andExpect(status().isOk());
        modificar(adminId, "{\"rol\":\"VENDEDOR\"}").andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Debe existir al menos un ADMIN activo."));
        mvc.perform(bearer(delete("/api/v1/usuarios/" + adminId), admin)).andExpect(status().isConflict());
        modificar(adminId, "{\"activo\":false}").andExpect(status().isConflict());
        assertThat(usuarios.findAll().stream().filter(u -> u.isActivo() && u.getRol() == Rol.ADMIN).count()).isEqualTo(1);
    }

    @ParameterizedTest @ValueSource(strings = {"{\"rol\":\"CLIENTE\"}", "{\"activo\":false}"})
    void dosAdministradoresConcurrentesNoPuedenRetirarseMutuamenteElAcceso(String cambios) throws Exception {
        Usuario segundo = crearUsuario("segundo@gmail.com", Rol.ADMIN);
        String jwtSegundo = token(segundo, Rol.ADMIN);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        try {
            Future<Integer> a = pool.submit(() -> {
                inicio.await();
                return mvc.perform(bearer(patch("/api/v1/usuarios/" + segundo.getId()), admin)
                    .contentType(MediaType.APPLICATION_JSON).content(cambios)).andReturn().getResponse().getStatus();
            });
            Future<Integer> b = pool.submit(() -> {
                inicio.await();
                return mvc.perform(bearer(patch("/api/v1/usuarios/" + adminId), jwtSegundo)
                    .contentType(MediaType.APPLICATION_JSON).content(cambios)).andReturn().getResponse().getStatus();
            });
            inicio.countDown();
            List<Integer> estados = List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS));
            assertThat(estados).allMatch(estado -> Set.of(200, 401, 403, 409).contains(estado));
            assertThat(estados.stream().filter(estado -> estado == 200).count()).isEqualTo(1);
            assertThat(usuarios.findAll().stream().filter(u -> u.isActivo() && u.getRol() == Rol.ADMIN).count()).isEqualTo(1);
        } finally { pool.shutdownNow(); }
    }

    @Test void bajaInvalidaJwtYLoginConservaPedidosYPermiteReactivar() throws Exception {
        Producto producto = productos.saveAndFlush(new Producto(new ProductoDtos.Crear("Martillo", "Herramientas", new BigDecimal("8990"), 3, null, null)));
        String compra = json.writeValueAsString(Map.of("tipoEntrega", "RETIRO", "items", List.of(Map.of("productoId", producto.getId(), "cantidad", 1))));
        JsonNode pedido = body(mvc.perform(bearer(post("/api/v1/pedidos"), cliente).contentType(MediaType.APPLICATION_JSON).content(compra))
            .andExpect(status().isCreated()).andReturn());
        mvc.perform(bearer(delete("/api/v1/usuarios/" + clienteId), admin)).andExpect(status().isNoContent());
        mvc.perform(bearer(get("/api/v1/auth/me"), cliente)).andExpect(status().isUnauthorized());
        autenticar("cliente@gmail.com", "Prueba123!").andExpect(status().isUnauthorized());
        mvc.perform(bearer(get("/api/v1/pedidos/" + pedido.get("id").asText()), admin)).andExpect(status().isOk())
            .andExpect(jsonPath("$.usuarioId").value(clienteId.toString()));
        modificar(clienteId, "{\"activo\":true,\"password\":\"NuevaClave123!\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist());
        autenticar("cliente@gmail.com", "Prueba123!").andExpect(status().isUnauthorized());
        autenticar("cliente@gmail.com", "NuevaClave123!").andExpect(status().isOk()).andExpect(jsonPath("$.usuario.activo").value(true));
        assertThat(passwords.matches("NuevaClave123!", usuarios.findById(clienteId).orElseThrow().getPasswordHash())).isTrue();
    }

    static Stream<String> passwordsInvalidas() { return Stream.of("", "       ", "1234567", "a".repeat(73), "\u00e1".repeat(37)); }

    @ParameterizedTest @MethodSource("passwordsInvalidas")
    void contrasenaInvalidaSeRechazaIgualEnRegistroAltaYEdicion(String password) throws Exception {
        ObjectNode datos = (ObjectNode) json.readTree(datosUsuario("nueva@gmail.com"));
        datos.put("password", password);
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        datos.remove(List.of("rol", "activo"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString()))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        modificar(clienteId, json.writeValueAsString(Map.of("password", password))).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        assertThat(usuarios.findById(clienteId).orElseThrow().getPasswordHash()).isEqualTo(hash);
        assertThat(usuarios.count()).isEqualTo(3);
    }

    static Stream<String> passwordsValidas() { return Stream.of("12345678", "a".repeat(72), "\u00e1".repeat(4), "\u00e1".repeat(36)); }

    @ParameterizedTest @MethodSource("passwordsValidas")
    void admiteLosLimitesDeBytesUtf8YPermiteLogin(String password) throws Exception {
        AuthDtos.Registro datos = new AuthDtos.Registro("Ana", "Prueba", "limites@gmail.com", password);
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(datos)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE"));
        autenticar("limites@gmail.com", password).andExpect(status().isOk());
        modificar(clienteId, json.writeValueAsString(Map.of("password", password))).andExpect(status().isOk());
        autenticar("cliente@gmail.com", password).andExpect(status().isOk());
    }

    @Test void loginConMasDe72BytesNoLanzaErrorDeBCrypt() throws Exception {
        autenticar("cliente@gmail.com", "\u00e1".repeat(37)).andExpect(status().isUnauthorized());
    }

    @Test void registroPersistePerfilYLoPublicaEnLoginYMeSinHashes() throws Exception {
        AuthDtos.Registro datos = new AuthDtos.Registro("Ana", "Prueba", "perfil@gmail.com", "Segura123!",
            "12.345.678-5", " Metropolitana ", " Santiago ", " Calle Uno 123 ");
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(datos)))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.run").value("123456785")).andExpect(jsonPath("$.activo").value(true));
        Usuario guardado = usuarios.findByCorreo("perfil@gmail.com").orElseThrow();
        assertThat(guardado.getRun()).isEqualTo("123456785");
        assertThat(guardado.getRegion()).isEqualTo("Metropolitana");
        assertThat(guardado.getComuna()).isEqualTo("Santiago");
        assertThat(guardado.getDireccion()).isEqualTo("Calle Uno 123");
        JsonNode sesion = body(autenticar("perfil@gmail.com", "Segura123!").andExpect(status().isOk())
            .andExpect(jsonPath("$.usuario.rol").value("CLIENTE")).andExpect(jsonPath("$.usuario.run").value("123456785"))
            .andExpect(jsonPath("$.usuario.region").value("Metropolitana")).andExpect(jsonPath("$.usuario.comuna").value("Santiago"))
            .andExpect(jsonPath("$.usuario.direccion").value("Calle Uno 123")).andExpect(jsonPath("$.usuario.passwordHash").doesNotExist()).andReturn());
        mvc.perform(bearer(get("/api/v1/auth/me"), sesion.get("token").asText())).andExpect(status().isOk())
            .andExpect(jsonPath("$.rol").value("CLIENTE")).andExpect(jsonPath("$.run").value("123456785"))
            .andExpect(jsonPath("$.region").value("Metropolitana")).andExpect(jsonPath("$.comuna").value("Santiago"))
            .andExpect(jsonPath("$.direccion").value("Calle Uno 123")).andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test void perfilOpcionalAdmiteRegistrosAnterioresYRunConK() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(new AuthDtos.Registro("Ana", "Prueba", "simple@gmail.com", "Segura123!"))))
            .andExpect(status().isCreated());
        Usuario simple = usuarios.findByCorreo("simple@gmail.com").orElseThrow();
        assertThat(simple.getRun()).isNull(); assertThat(simple.getDireccion()).isNull();
        modificar(clienteId, "{\"run\":\"6.000.000-k\",\"region\":\"Biobio\"}").andExpect(status().isOk())
            .andExpect(jsonPath("$.run").value("6000000K"));
        modificar(clienteId, "{\"comuna\":\"Concepcion\"}").andExpect(status().isOk()).andExpect(jsonPath("$.run").value("6000000K"))
            .andExpect(jsonPath("$.region").value("Biobio"));
        modificar(clienteId, "{\"run\":\"\",\"region\":\"  \"}").andExpect(status().isOk());
        Usuario actualizado = usuarios.findById(clienteId).orElseThrow();
        assertThat(actualizado.getRun()).isNull(); assertThat(actualizado.getRegion()).isNull();
        assertThat(actualizado.getComuna()).isEqualTo("Concepcion");
    }

    @ParameterizedTest @ValueSource(strings = {"12.345.678-9", "abc", "0-0", "12345678X", "99999999999"})
    void runInvalidoNoSeGuardaEnRegistroAltaNiEdicion(String run) throws Exception {
        ObjectNode datos = (ObjectNode) json.readTree(datosUsuario("run@gmail.com")); datos.put("run", run);
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isBadRequest());
        datos.remove(List.of("rol", "activo"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isBadRequest());
        modificar(clienteId, json.writeValueAsString(Map.of("run", run))).andExpect(status().isBadRequest());
        assertThat(usuarios.findById(clienteId).orElseThrow().getRun()).isNull();
        assertThat(usuarios.count()).isEqualTo(3);
    }

    @Test void runDuplicadoNormalizadoSeRechazaEnRegistroAltaYEdicionInclusoTrasBaja() throws Exception {
        modificar(clienteId, "{\"run\":\"12.345.678-5\"}").andExpect(status().isOk());
        modificar(clienteId, "{\"run\":\"123456785\"}").andExpect(status().isOk());
        ObjectNode datos = (ObjectNode) json.readTree(datosUsuario("duplicado@gmail.com")); datos.put("run", "12345678-5");
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isConflict());
        datos.remove(List.of("rol", "activo"));
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isConflict());
        UUID vendedorId = usuarios.findByCorreo("vendedor@gmail.com").orElseThrow().getId();
        modificar(vendedorId, "{\"run\":\"12.345.678-5\"}").andExpect(status().isConflict());
        mvc.perform(bearer(delete("/api/v1/usuarios/" + clienteId), admin)).andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(datos.toString())).andExpect(status().isConflict());
        assertThat(usuarios.findById(vendedorId).orElseThrow().getRun()).isNull();
    }

    @Test void correoDuplicadoSeRechazaEnAltaYEdicionSinDistinguirMayusculas() throws Exception {
        mvc.perform(bearer(post("/api/v1/usuarios"), admin).contentType(MediaType.APPLICATION_JSON).content(datosUsuario("CLIENTE@gmail.com")))
            .andExpect(status().isConflict());
        modificar(clienteId, "{\"correo\":\"VENDEDOR@gmail.com\"}").andExpect(status().isConflict());
        modificar(clienteId, "{\"correo\":\"CLIENTE@gmail.com\"}").andExpect(status().isOk()).andExpect(jsonPath("$.correo").value("cliente@gmail.com"));
        assertThat(usuarios.count()).isEqualTo(3);
    }

    @Test void contactoPublicoPersisteYConfirmaGuardadoConLecturaExclusivaAdmin() throws Exception {
        JsonNode respuesta = body(mvc.perform(post("/api/v1/contacto").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\" Ana Prueba \",\"correo\":\"ANA@gmail.com\",\"mensaje\":\" Necesito una cotizacion. \"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.mensaje").value("Tu mensaje ha sido guardado correctamente."))
            .andExpect(jsonPath("$.correo").doesNotExist()).andReturn());
        var guardado = contactos.findById(UUID.fromString(respuesta.get("id").asText())).orElseThrow();
        assertThat(guardado.getNombre()).isEqualTo("Ana Prueba"); assertThat(guardado.getCorreo()).isEqualTo("ana@gmail.com");
        assertThat(guardado.getMensaje()).isEqualTo("Necesito una cotizacion."); assertThat(guardado.getFecha()).isNotNull();
        mvc.perform(get("/api/v1/contacto")).andExpect(status().isUnauthorized());
        for (String jwt : List.of(cliente, vendedor)) mvc.perform(bearer(get("/api/v1/contacto"), jwt)).andExpect(status().isForbidden());
        mvc.perform(bearer(get("/api/v1/contacto"), admin)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(guardado.getId().toString())).andExpect(jsonPath("$[0].mensaje").value("Necesito una cotizacion."))
            .andExpect(jsonPath("$[0].correo").value("ana@gmail.com")).andExpect(jsonPath("$[0].fecha").exists());
    }

    @Test void contactoValidaCamposYNoPersisteFormulariosInvalidos() throws Exception {
        for (String datos : List.of("{}", "{\"nombre\":\" \",\"correo\":\"mal\",\"mensaje\":\" \"}",
                json.writeValueAsString(Map.of("nombre", "Ana", "correo", "ana@gmail.com", "mensaje", "a".repeat(5001))),
                "{\"nombre\":\"Ana\",\"correo\":\"ana@gmail.com\",\"mensaje\":\"Hola\",\"rol\":\"ADMIN\"}")) {
            mvc.perform(post("/api/v1/contacto").contentType(MediaType.APPLICATION_JSON).content(datos)).andExpect(status().isBadRequest());
        }
        assertThat(contactos.count()).isZero();
    }

    @Test void swaggerDocumentaUsuariosContactoYPerfil() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
            .andExpect(jsonPath("$.paths['/api/v1/usuarios'].get").exists()).andExpect(jsonPath("$.paths['/api/v1/usuarios'].post").exists())
            .andExpect(jsonPath("$.paths['/api/v1/usuarios/{id}'].get").exists()).andExpect(jsonPath("$.paths['/api/v1/usuarios/{id}'].patch").exists())
            .andExpect(jsonPath("$.paths['/api/v1/usuarios/{id}'].delete").exists()).andExpect(jsonPath("$.paths['/api/v1/contacto'].post").exists())
            .andExpect(jsonPath("$.paths['/api/v1/contacto'].get").exists()).andExpect(jsonPath("$.components.schemas.UsuarioView.properties.run").exists())
            .andExpect(jsonPath("$.components.schemas.UsuarioView.properties.activo").exists())
            .andExpect(jsonPath("$.paths['/api/v1/usuarios'].post.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/UsuarioCrear"))
            .andExpect(jsonPath("$.paths['/api/v1/usuarios/{id}'].patch.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/UsuarioCambios"))
            .andExpect(jsonPath("$.paths['/api/v1/contacto'].post.requestBody.content['application/json'].schema['$ref']").value("#/components/schemas/ContactoCrear"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }
}
