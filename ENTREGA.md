# Backend integrado para revisión de entrega 3

Este backend se integra mediante API REST con el [frontend React](https://github.com/Den11sMor/proyecto_v2/tree/LuisDev). Ver [docs/INICIAR_PROYECTO.md](docs/INICIAR_PROYECTO.md) para iniciar ambas aplicaciones y [docs/RESULTADOS_PRUEBAS.txt](docs/RESULTADOS_PRUEBAS.txt) para los resultados de esta versión.

## Funciones

- Registro público de CLIENTE con perfil, RUN chileno validado y correo único.
- Login con BCrypt y JWT; consulta del perfil autenticado, firma/emisor/vencimiento y rol vigente en la base de datos.
- CRUD de productos con escritura exclusiva ADMIN y eliminación lógica que conserva el historial.
- Pedidos transaccionales con precios calculados por el servidor, descuento de stock, consulta por propietario y seguimiento del personal.
- CRUD administrativo de usuarios: perfiles, contraseña opcional al editar, roles y baja lógica. Se impide retirar el acceso propio y dejar sin administradores activos.
- Consultas de contacto guardadas en la base; recepción pública y lectura exclusiva ADMIN.
- Swagger/OpenAPI con esquema Bearer y contratos de cada módulo.

## Demostración

Iniciar con perfil `demo`; usar `admin@losmaestros.cl` / `DemoAdmin123!`. Los datos son ficticios y el arranque no reemplaza cuentas existentes. Registrar un cliente desde React, iniciar sesión, comprar un producto y mostrar el pedido en la administración. Enviar contacto y leerlo como ADMIN. Usar Swagger para mostrar 401 sin token y 403 cuando un cliente intenta una operación administrativa.

## Persistencia

Por defecto se utiliza H2 en archivos bajo `data/`. Las pruebas automatizadas de integración usan H2 en memoria aislada. El perfil `prod` permite configurar MySQL mediante variables de entorno y requiere `JWT_SECRET`; no se incluye una base ni credenciales privadas. MySQL requiere verificación contra el servidor que utilizará el grupo.

No se procesan pagos reales ni se envían correos. El flujo de compra y los mensajes sí se guardan en la base de datos.
