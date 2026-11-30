# Backend de Ferreteria Los Maestros

API REST de entrega 3 con Java 17, Spring Boot 3.5, Spring Security, JWT, JPA y Swagger. Rama de esta entrega: **LuisDev**. Se integra con el [frontend React de Ferretería Los Maestros](https://github.com/Den11sMor/proyecto_v2/tree/LuisDev). Incluye autenticacion, catalogo, pedidos, administracion de usuarios y contacto persistido.

La [guía de inicio completo](docs/INICIAR_PROYECTO.md) explica cómo descargar y ejecutar ambos repositorios. La [guía para la exposición](docs/GUIA_PRESENTACION_FERRETERIA.txt), los [resultados de pruebas](docs/RESULTADOS_PRUEBAS.txt) y las [evidencias](docs/evidencia) están incluidos para la revisión del grupo.

## Requisitos de la entrega

| Requisito | Implementacion |
| --- | --- |
| Registro e inicio de sesion | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, contrasenas BCrypt y correos unicos |
| CRUD de productos | Listar, consultar, crear, reemplazar, editar parcialmente y eliminar del catalogo |
| CRUD de usuarios | Solo ADMIN; perfiles, roles, activacion y baja logica con proteccion del administrador propio y del ultimo ADMIN activo |
| Contacto | Formulario publico persistido y bandeja de consultas exclusiva de ADMIN |
| Otro flujo de tienda | Pedidos con retiro o despacho, calculo del total, descuento de stock, historial y estados |
| Creacion y validacion de JWT | Firma HS256, vencimiento, emisor, usuario vigente y permisos por rol |
| Swagger | `/swagger-ui/index.html`, esquema Bearer y documento `/v3/api-docs` |

## Ejecutar en Windows

Necesitas un JDK 17 o posterior. El Maven Wrapper esta incluido; no es necesario instalar Maven aparte.

Abre esta carpeta en IntelliJ o VS Code y en una terminal PowerShell ejecuta:

```powershell
# Solo si JAVA_HOME no apunta a tu JDK:
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'

.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

La primera ejecucion descarga dependencias. En Linux/macOS: `sh mvnw spring-boot:run -Dspring-boot.run.profiles=demo`.

Con el servidor iniciado:

- Swagger: <http://localhost:8088/swagger-ui/index.html>
- Estado: <http://localhost:8088/api/v1/salud>
- Catalogo: <http://localhost:8088/api/v1/productos>
- OpenAPI: <http://localhost:8088/v3/api-docs>

Para cambiar el puerto, define `PORT` antes de ejecutar. Si ejecutas el JAR generado: `java -jar target/ferreteria-api-1.0.0.jar --spring.profiles.active=demo`.

## Datos de demostracion

Solo el perfil `demo` crea cinco productos y esta cuenta ficticia si no existe:

```text
Correo: admin@losmaestros.cl
Contrasena: DemoAdmin123!
Rol: ADMIN
```

Puedes personalizarla definiendo `DEMO_ADMIN_PASSWORD` antes del primer inicio. El arranque no reemplaza las cuentas ni las contrasenas ya guardadas. Sin perfil `demo` no se crean administradores automaticamente. No actives `demo` junto con `prod`.

## Como demostrar los cinco puntos en Swagger

1. En Autenticacion, abre `POST /api/v1/auth/register`, pulsa Try it out y registra un cliente con este cuerpo:

```json
{"nombre":"Ana","apellidos":"Prueba","correo":"ana@gmail.com","password":"Cliente123!"}
```

2. Abre `POST /api/v1/auth/login` y envia correo y password. Copia el valor `token` de la respuesta.
3. Pulsa Authorize en Swagger y pega solo ese token. No agregues comillas ni el prefijo Bearer: Swagger lo agrega.
4. Ejecuta `GET /api/v1/auth/me` y muestra los datos del cliente sin contrasena.
5. Intenta crear un producto como cliente. Debe responder 403.
6. Inicia sesion como administrador demo y reemplaza el token en Authorize. Crea un producto, copia su `id`, consultalo y cambia solo el precio con PATCH. Los otros campos deben conservarse.
7. Vuelve al token del cliente. Crea un pedido usando un id del catalogo y una cantidad disponible:

```json
{"tipoEntrega":"RETIRO","items":[{"productoId":"REEMPLAZAR_POR_UUID_DEL_PRODUCTO","cantidad":2}]}
```

8. Consulta el producto: el stock debe disminuir. El total del pedido se calcula con el precio del servidor; el cliente no lo envia.
9. Prueba pedir mas unidades que el stock. Debe responder 409 sin crear pedido ni alterar inventario.
10. Consulta `GET /api/v1/pedidos`. Un cliente solo ve sus pedidos. ADMIN y VENDEDOR pueden consultar todos.
11. Como administrador, cambia el estado del pedido a PREPARACION y luego CANCELADO. El stock se repone una sola vez.
12. En Authorize, elimina la autorizacion y consulta pedidos. Debe responder 401. Un token manipulado o expirado tambien se rechaza.
13. Elimina el producto como administrador y comprueba que ya no esta en el catalogo. Se conserva internamente para no romper pedidos anteriores.

`requests.http` incluye ejemplos para una extension REST Client o para copiar los cuerpos en Postman.

## Rutas y permisos

| Metodo y ruta | Permiso |
| --- | --- |
| `POST /api/v1/auth/register` | Publico; siempre crea CLIENTE |
| `POST /api/v1/auth/login` | Publico |
| `GET /api/v1/auth/me` | JWT valido |
| `GET /api/v1/productos?buscar=texto` | Publico |
| `GET /api/v1/productos/{id}` | Publico |
| `POST /api/v1/productos` | ADMIN |
| `PUT /api/v1/productos/{id}` | ADMIN; datos completos |
| `PATCH /api/v1/productos/{id}` | ADMIN; campos parciales |
| `DELETE /api/v1/productos/{id}` | ADMIN |
| `POST /api/v1/pedidos` | JWT valido |
| `GET /api/v1/pedidos` | Propios para CLIENTE; todos para personal |
| `GET /api/v1/pedidos/{id}` | Propietario o personal |
| `PATCH /api/v1/pedidos/{id}/estado` | ADMIN o VENDEDOR |
| `GET /api/v1/usuarios` | ADMIN; incluye cuentas activas e inactivas |
| `GET /api/v1/usuarios/{id}` | ADMIN |
| `POST /api/v1/usuarios` | ADMIN; responde 201 |
| `PATCH /api/v1/usuarios/{id}` | ADMIN; campos parciales |
| `DELETE /api/v1/usuarios/{id}` | ADMIN; baja logica, responde 204 sin cuerpo |
| `POST /api/v1/contacto` | Publico; guarda el mensaje, responde 201 |
| `GET /api/v1/contacto` | ADMIN; lista las consultas mas recientes primero |

Estados: PENDIENTE -> PREPARACION -> ENTREGADO para retiro; PENDIENTE -> PREPARACION -> DESPACHADO -> ENTREGADO para despacho. Se permite cancelar desde PENDIENTE o PREPARACION. Repetir el mismo estado no produce efectos duplicados.

## Contrato de usuarios, perfil y contacto

El registro publico acepta `nombre`, `apellidos`, `correo` y `password`, mas los campos opcionales `run`, `region`, `comuna` y `direccion`. Siempre crea un CLIENTE activo; enviar `rol` o `activo` en ese endpoint responde 400. Los cuerpos anteriores sin perfil siguen siendo validos.

`POST /api/v1/usuarios` permite al ADMIN crear una cuenta con este cuerpo:

```json
{"nombre":"Ana","apellidos":"Prueba","correo":"ana@gmail.com","password":"Cliente123!","rol":"VENDEDOR","activo":true,"run":"12.345.678-5","region":"Metropolitana","comuna":"Santiago","direccion":"Calle Uno 123"}
```

Los roles admitidos son `ADMIN`, `VENDEDOR` y `CLIENTE`, en mayusculas. `activo` omitido al crear toma el valor `true`. El perfil es opcional. Las contrasenas se validan entre 8 y 72 bytes UTF-8 y se guardan con BCrypt; las respuestas nunca incluyen contrasenas ni hashes.

La vista de usuario es `{id,nombre,apellidos,correo,rol,activo,run,region,comuna,direccion}`. Login la devuelve dentro de `usuario`; `GET /api/v1/auth/me` la devuelve directamente, conservando el contrato anterior. Listar usuarios devuelve un arreglo de estas vistas.

`PATCH /api/v1/usuarios/{id}` recibe solo los campos que se desean cambiar. Omitir un campo o enviarlo como `null` conserva su valor. Omite `password` si el formulario la deja vacia: enviarla como `""` responde 400. Para limpiar un campo opcional del perfil, envia `""`. Por ejemplo:

```json
{"comuna":"Providencia","direccion":"Calle Dos 456","activo":true}
```

El RUN acepta formato chileno con puntos y guion (`12.345.678-5`), solo guion (`12345678-5`) o normalizado (`123456785`). Verifica el DV por modulo 11 y almacena/devuelve el valor sin puntos ni guion, con `K` mayuscula. El RUN invalido responde 400 y el duplicado responde 409, incluso si pertenece a una cuenta inactiva. Los correos tambien son unicos, sin distinguir mayusculas.

La baja conserva la cuenta y sus pedidos, establece `activo=false` e impide login y acceso con JWT existentes. Se puede reactivar mediante PATCH. La cuenta ADMIN propia no puede eliminarse, desactivarse ni degradarse. Tampoco se permite retirar al ultimo ADMIN activo; estos conflictos responden 409. Los cambios administrativos se bloquean y revalidan en una transaccion para proteger tambien las peticiones concurrentes.

El contacto publico recibe:

```json
{"nombre":"Ana Prueba","correo":"ana@gmail.com","mensaje":"Necesito una cotizacion."}
```

La respuesta 201 es `{ "id": "UUID", "mensaje": "Tu mensaje ha sido guardado correctamente." }`. El mensaje se persiste en la base de datos y la confirmacion informa su guardado. `GET /api/v1/contacto`, solo para ADMIN, devuelve un arreglo de `{id,nombre,correo,mensaje,fecha}`, donde `fecha` es una fecha/hora ISO 8601 generada por el servidor. Nombre y correo admiten hasta 100 caracteres y mensaje hasta 5000; los tres son obligatorios.

Los errores conservan `message` y `errors` para el cliente React: 400 para datos invalidos, 401 sin una sesion valida, 403 sin permisos, 404 para un usuario ausente y 409 para duplicados o conflictos de administracion.

## Persistencia, JWT y conexion de React

Por defecto se usa una base H2 real en archivos `data/ferreteria.mv.db`, no localStorage. Los datos sobreviven al reinicio. No se versiona ese directorio ni se habilita la consola H2.

La duracion del JWT es 60 minutos. Si no defines `JWT_SECRET`, el perfil local crea una clave aleatoria temporal y los tokens anteriores dejan de ser validos al reiniciar; puedes volver a iniciar sesion. En produccion la clave es obligatoria. Debe ser Base64 de al menos 32 bytes aleatorios. Nunca publiques una clave real en Git.

La API admite CORS desde los puertos locales 5173 y 5178. Ajusta `CORS_ORIGINS` si tu React utiliza otro origen. Las peticiones autenticadas llevan `Authorization: Bearer <token>`.

El frontend React de la raiz del paquete ya integra llamadas HTTP para autenticacion, productos, pedidos, usuarios y contacto. Sus peticiones protegidas utilizan el JWT del login y los formularios pueden leer `message` y `errors` de la API. Los ids son UUID generados por la base de datos. Las imagenes son rutas/URLs devueltas como texto; este backend no contiene ni aloja las fotos del frontend.

## MySQL opcional

El perfil `prod` permite usar una base MySQL existente. Configura estas variables con tus propios datos:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'prod'
$env:DB_URL = 'jdbc:mysql://localhost:3306/ferreteria'
$env:DB_USERNAME = 'usuario_de_la_app'
$env:DB_PASSWORD = 'TU_CONTRASENA'
$env:JWT_SECRET = 'TU_CLAVE_BASE64_DE_32_BYTES_O_MAS'
.\mvnw.cmd spring-boot:run
```

No se requieren esos datos para demostrar la entrega con H2. El perfil MySQL debe comprobarse en el entorno donde se disponga de esa base; las pruebas automatizadas de este proyecto usan H2. `ddl-auto=update` facilita la entrega academica; una puesta en produccion requiere migraciones de esquema, HTTPS y configuracion operativa.

## Compilar y probar

```powershell
.\mvnw.cmd verify
```

Las pruebas levantan Spring y una H2 aislada en memoria. Comprueban autenticacion, permisos, CRUD, datos invalidos, JWT alterado/expirado, pedidos ajenos, transacciones, cancelaciones y compras concurrentes.

Se agrego `UsuariosContactoIntegrationTest` con casos de CRUD y permisos de usuarios, perfil opcional, DV y duplicados de RUN, limites UTF-8 de contrasenas, retiro de permisos, proteccion del ultimo ADMIN, conservacion de pedidos y persistencia/lectura de contacto. Estas pruebas nuevas estan pendientes de ejecutar con `verify`; su incorporacion no implica una verificacion exitosa. La ejecucion de Maven se coordina manualmente para evitar verificaciones simultaneas.

Con el servidor demo iniciado, tambien puedes ejecutar estas comprobaciones HTTP reales con Node.js 18 o posterior:

```powershell
node scripts/probar-api.mjs
```

El resultado se guarda en `evidencia/prueba-http.json` sin JWT ni contrasenas. Si despues reinicias el servidor, puedes verificar persistencia con `node scripts/probar-api.mjs --persistencia`.

## Organizacion del codigo

- `auth`: usuarios, registro, login y generacion del token.
- `usuarios`: contratos y operaciones de administracion de cuentas y perfiles.
- `contacto`: formulario publico, mensajes persistidos y consulta administrativa.
- `productos`: entidad, validaciones, CRUD y acceso al inventario.
- `pedidos`: compras, historial, seguimiento y actualizacion transaccional de stock.
- `config`: seguridad, JWT, CORS, Swagger y datos de demostracion.
- `common`: respuestas de error JSON y estado del servicio.

Los comentarios cortos en las funciones explican las decisiones que pueden preguntarse en una exposicion: rol de cliente fijo al registrarse, precios del servidor, bloqueo del inventario y reposicion al cancelar.

## Referencias tecnicas

- [Requisitos de Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/system-requirements.html)
- [Validacion JWT de Spring Security](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [Compatibilidad de springdoc con Spring Boot](https://springdoc.org/v2/)

El nombre del commit de entrega se acuerda con el estudiante antes de publicar los cambios.

## Si Java falla al abrir sockets en Windows

Si el arranque muestra `Unable to establish loopback connection` y `Invalid argument: connect`, prueba una carpeta temporal existente con una ruta corta. Este entorno de Windows requirio ese ajuste para iniciar Tomcat; no fue necesario cambiar el codigo de la API.

```powershell
java "-Djdk.net.unixdomain.tmpdir=C:\ruta\corta\existente" -jar target/ferreteria-api-1.0.0.jar --spring.profiles.active=demo
```

Java limita la longitud de estas direcciones locales. Referencia: [propiedad de directorio temporal de sockets](https://docs.oracle.com/en/java/javase/16/core/networking-properties.html).
