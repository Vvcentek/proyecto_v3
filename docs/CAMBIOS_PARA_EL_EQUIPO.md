# Qué revisar en la entrega 3

Las rutas de esta guía asumen las carpetas `frontend` y `backend` descritas en [INICIAR_PROYECTO.md](INICIAR_PROYECTO.md). Todo el código forma una aplicación integrada; los servicios se revisan junto con sus páginas y configuración correspondientes.

## Productos y carrito

- `frontend/src/services/productosService.js`: cambia localStorage por GET/POST/PATCH/DELETE.
- `frontend/src/pages/productos.jsx`, `inicio.jsx`, `producto.detalle.jsx`: esperan consultas y muestran carga, errores y resultados vacíos.
- `frontend/src/components/products/ProductCard.jsx`: conserva imágenes, CLP y stock; compra rápida con validación real.
- `frontend/src/services/carritoService.js`: conserva carrito local, consulta precio/stock actuales y comprueba cantidades acumuladas.
- `frontend/src/pages/carrito.jsx`: conecta filas, importes y contador, permite retiro/despacho y confirma un pedido real.
- `frontend/src/components/cart/`: componentes completos para filas y resumen con IVA incluido.
- `frontend/src/pages/admin/productos-admin.jsx` y `producto-form.jsx`: CRUD conectado y edición con ruta `/admin/productos/:id`.

## Autenticación y usuarios

- `frontend/src/services/api.js`: URL por entorno, JSON, Bearer, errores y limpieza ante 401.
- `frontend/src/services/authService.js`: registro/login por API, token de pestaña, perfil `/me`, vencimiento y sesión compartida.
- `frontend/src/hooks/useAuth.js`: sincroniza todas las vistas con una sola sesión.
- `frontend/src/pages/login.jsx`, `registro.jsx`: formularios asíncronos con mensajes del servidor y perfil persistido.
- `frontend/src/layouts/AdminLayout/AdminLayout.jsx`: protege el panel, incluye VENDEDOR para pedidos y restringe funciones ADMIN.
- `frontend/src/App.jsx`: rutas de edición y restricciones según rol.
- `frontend/src/pages/admin/usuarios-admin.jsx`, `usuario-form.jsx` y `services/usuariosService.js`: creación, edición, cambio de rol y baja lógica reales.
- `backend/src/main/java/cl/losmaestros/api/auth/`: perfil/RUN, contraseñas y DTOs sin datos secretos.
- `backend/src/main/java/cl/losmaestros/api/usuarios/`: CRUD exclusivo ADMIN y protección de cuenta propia/último administrador.

## Pedidos, contacto y contenido

- `frontend/src/services/pedidosService.js` y `pages/pedidos.jsx`: compra, historial y seguimiento con datos del servidor.
- `frontend/src/services/contactosService.js`, `pages/contacto.jsx` y `pages/admin/contactos-admin.jsx`: recepción persistente y bandeja ADMIN.
- `backend/src/main/java/cl/losmaestros/api/contacto/`: validaciones y guardado de consultas.
- `backend/src/main/java/cl/losmaestros/api/config/`: permisos, CORS y Swagger actualizados.
- Los artículos, Nosotros, imágenes y temática de ferretería se conservaron y revisaron.

## Cómo explicar y comprobar

Consultar `GUIA_EXPOSICION.md`, `REVISION_MANUAL.md` y `RESULTADOS_PRUEBAS.txt`. Las funciones incluyen comentarios breves para seguir el propósito de cada paso. El frontend y backend necesitan estar iniciados simultáneamente para revisar los flujos reales.

La entrega se publica en la rama LuisDev de los dos repositorios enlazados en la guía de inicio. El código corresponde a la versión revisada y probada del paquete ZIP.
