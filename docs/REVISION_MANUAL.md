# Revisión en grupo

Arrancar backend con perfil demo y frontend según LEEME.txt. Usar una base local de revisión. Este listado es para que el grupo lo ejecute: las comprobaciones automatizadas se registran aparte en RESULTADOS_PRUEBAS.txt.

- [ ] Catálogo carga productos e imágenes desde la API.
- [ ] Buscar por nombre y categoría, incluyendo tildes y mayúsculas.
- [ ] Abrir detalle y comprobar nombre, precio y existencias.
- [ ] Agregar al carrito, sumar unidades y comprobar contador.
- [ ] Cambiar cantidad, subtotal e IVA incluido; rechazar stock insuficiente.
- [ ] Eliminar un artículo, vaciar y recargar para comprobar persistencia.
- [ ] Registrar cliente con RUN válido y dirección; rechazar correo o RUN duplicados.
- [ ] Login válido e inválido, recarga de sesión y cierre de sesión.
- [ ] Un visitante no accede a pedidos ni administración.
- [ ] Un cliente no accede al panel ni modifica productos mediante la API.
- [ ] ADMIN crea, edita y elimina un producto; recargar confirma persistencia.
- [ ] ADMIN crea, edita y desactiva usuarios; contraseña vacía al editar conserva la anterior.
- [ ] VENDEDOR puede consultar/gestionar pedidos y no administrar usuarios/productos.
- [ ] Confirmar pedido con retiro y con despacho; dirección obligatoria para despacho.
- [ ] Comprobar pedido e importe en Mis pedidos y descuento de stock en catálogo.
- [ ] Un cliente no puede consultar los pedidos de otro.
- [ ] ADMIN/VENDEDOR avanzan estados permitidos; cancelar repone stock sin duplicarlo.
- [ ] Enviar contacto, recargar e ingresar como ADMIN para leer la consulta.
- [ ] Abrir los dos artículos de blog, Nosotros y sus enlaces/imágenes.
- [ ] Detener backend: se muestra un error y no un éxito falso.
- [ ] Probar token manipulado/vencido: API responde 401 y la sesión se limpia.
- [ ] Abrir Swagger y probar CRUD con y sin autorización.

Al exponer, mostrar Network del navegador y seguir una petición desde la página hasta el controlador, servicio, repositorio y base de datos.
