# Guía para explicar la entrega 3

La pauta entregada asigna 40% al encargo y 60% a la presentación individual. El profesor escogerá páginas: cada integrante debe conocer el flujo completo, aunque haya trabajado principalmente en una parte.

Para revisar desde GitHub, descargar los dos repositorios en carpetas `frontend` y `backend` siguiendo [INICIAR_PROYECTO.md](INICIAR_PROYECTO.md). Esas carpetas son la base de las rutas usadas aquí.

## El recorrido de una petición

1. La página React recibe los datos de un formulario o de la URL.
2. El servicio de `frontend/src/services/` llama a `apiRequest` de `api.js`.
3. `fetch` envía HTTP y JSON. En rutas protegidas agrega `Authorization: Bearer ...`.
4. Spring Security comprueba la firma, vigencia y usuario del JWT. El controlador recibe el JSON validado.
5. El servicio Java aplica reglas de negocio. El repositorio JPA lee o guarda en la base de datos.
6. El controlador devuelve un DTO sin contraseñas. React espera esa respuesta y actualiza la pantalla; si falla muestra el error.

`await` espera una operación asíncrona sin bloquear el navegador. `useState` guarda el estado de una pantalla. `useEffect` inicia consultas al montar una página. El hook de sesión usa `useSyncExternalStore` para compartir el mismo usuario entre Navbar y rutas.

## Integrante 1: productos, catálogo y carrito

- Páginas: `frontend/src/pages/productos.jsx`, `producto.detalle.jsx`, `carrito.jsx`.
- Servicios: `productosService.js`, `carritoService.js`, `pedidosService.js`.
- Backend: `productos/ProductoController.java`, `ProductoService.java`, `ProductoRepository.java`.
- Explicar GET para catálogo/detalle, POST para crear, PATCH para modificar campos y DELETE para retirar del catálogo.
- La búsqueda compara nombre y categoría sin distinguir tildes o mayúsculas.
- El contador suma unidades del carrito y se actualiza con el evento de almacenamiento.
- El stock se comprueba con el catálogo del servidor. La comprobación definitiva ocurre al crear el pedido, porque otra compra podría consumir existencias después de agregar al carrito.

Demostración sugerida: abrir catálogo, buscar una categoría, abrir detalle, agregar, cambiar cantidad, comprobar subtotal, recargar y confirmar pedido. Mostrar el cuerpo de la petición y el total devuelto.

## Integrante 2: autenticación, usuarios y administración

- Páginas: `frontend/src/pages/login.jsx`, `registro.jsx`, `pages/admin/usuario-form.jsx`.
- Sesión: `services/authService.js`, `services/api.js`, `hooks/useAuth.js`.
- Permisos de pantalla: `layouts/AdminLayout/AdminLayout.jsx` y `App.jsx`.
- Backend: `auth/AuthController.java`, `AuthService.java`, `config/SecurityConfig.java`, módulo de administración de usuarios.
- El registro público no elige rol: el servidor asigna CLIENTE. ADMIN puede gestionar otros usuarios con las restricciones del backend.
- BCrypt guarda un hash de contraseña. No es una contraseña cifrada que la aplicación deba descifrar; se compara con el algoritmo durante el login.
- El JWT está firmado y vence. Su contenido no es secreto: la firma evita aceptar cambios. La API vuelve a consultar el usuario y rol vigentes.
- `sessionStorage` conserva el token durante recargas de la pestaña. `/auth/me` verifica el perfil antes de habilitar rutas. Cerrar sesión borra el token y cambia todas las vistas.
- 401 significa ausencia o invalidez de autenticación. 403 significa que hay autenticación pero no permiso suficiente.

Demostración sugerida: registrar cliente, rechazar duplicado, probar contraseña incorrecta, ingresar, recargar, intentar `/admin`, salir e ingresar como administrador. Mostrar la pestaña Network y el encabezado Bearer.

## Integrante 3: pedidos, persistencia y flujo completo

- Servicio React: `services/pedidosService.js`; páginas `carrito.jsx` y `pedidos.jsx`.
- Backend: `pedidos/PedidoController.java`, `PedidoService.java`, `PedidoRepository.java`, `Pedido.java`, `ItemPedido.java`.
- Se envían IDs y cantidades, nunca un total decidido por el cliente.
- Una transacción guarda el pedido y descuenta stock juntos. Los bloqueos de inventario evitan vender dos veces la última unidad.
- Un cliente solo ve sus pedidos; ADMIN/VENDEDOR ven el conjunto y modifican estados permitidos.
- Cancelar un pedido permitido repone stock una sola vez. Los estados finales no admiten transiciones arbitrarias.
- Contacto guarda consultas reales; el administrador puede leerlas. No se anuncia el envío de email.

## Swagger y base de datos

Abrir `http://localhost:8088/swagger-ui/index.html`, registrar/iniciar sesión, copiar el JWT y usar Authorize. Probar un GET público, un recurso protegido sin token (401), un CRUD como cliente (403) y la misma operación como ADMIN.

Las entidades `@Entity` representan tablas. Los repositorios extienden JPA. Los DTOs separan los datos de entrada/salida de los objetos persistidos. Las validaciones rechazan campos vacíos, cantidades inválidas, correos duplicados y datos no admitidos.

La base H2 se guarda en `backend/data`. Reiniciar el backend conserva registros; la clave JWT temporal cambia por defecto y requiere iniciar sesión otra vez. MySQL se configura con el perfil `prod` y variables de entorno, sin escribir credenciales en el código.

## Preguntas para ensayar

- ¿Qué función ejecuta `fetch` y dónde se configura la URL?
- ¿Qué diferencia existe entre ocultar un botón y proteger un endpoint?
- ¿Qué sucede si se edita un rol guardado en el navegador?
- ¿Por qué se espera el resultado HTTP antes de mostrar éxito?
- ¿Por qué el total y el stock se calculan en el backend?
- ¿Cómo se conservan datos al reiniciar y cómo se conserva sesión al recargar?
- ¿Qué pruebas demuestran que un usuario no ve pedidos ajenos?
