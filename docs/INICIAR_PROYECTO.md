# Descargar y ejecutar la entrega 3

La aplicación utiliza dos repositorios, ambos en la rama **LuisDev**:

- [Frontend React: Den11sMor/proyecto_v2](https://github.com/Den11sMor/proyecto_v2/tree/LuisDev).
- [Backend Spring Boot: Vvcentek/proyecto_v3](https://github.com/Vvcentek/proyecto_v3/tree/LuisDev).

## Descargar

Desde una carpeta de trabajo, con Git instalado:

```powershell
mkdir ferreteria
cd ferreteria
git clone --branch LuisDev https://github.com/Den11sMor/proyecto_v2.git frontend
git clone --branch LuisDev https://github.com/Vvcentek/proyecto_v3.git backend
```

Abrir la carpeta `ferreteria` en Visual Studio Code. Debe contener `frontend` y `backend`. También se puede descargar cada rama como ZIP desde GitHub: comprobar que se seleccionó **LuisDev** y abrir las carpetas extraídas que contienen `package.json` y `pom.xml`, respectivamente.

Las rutas `frontend/...` y `backend/...` utilizadas en las guías de exposición se refieren a esta organización de las dos carpetas.

## Requisitos

- Node.js 24 o superior, con npm/npx. La validación registrada se realizó con Node.js 24.
- JDK 17 y `JAVA_HOME` apuntando al JDK instalado.
- Internet en la primera instalación para descargar dependencias.
- Google Chrome para los recorridos E2E opcionales.

## Primera terminal: backend

Desde la carpeta `ferreteria`:

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Si Java está instalado en `C:\Program Files\Java\jdk-17`, se puede configurar para esa terminal antes de ejecutar Maven:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Utilizar la ruta real del JDK de cada computador. Esperar `Started FerreteriaApplication` y mantener esa terminal abierta.

## Segunda terminal: frontend

Abrir otra terminal desde `ferreteria`. Ejecutar la instalación y esperar a que termine:

```powershell
cd frontend
npx.cmd pnpm@11.25.0 install --frozen-lockfile
```

Si npx solicita confirmación para instalar pnpm, aceptar. Después:

```powershell
npx.cmd pnpm@11.25.0 dev
```

En Linux/macOS usar `sh mvnw` para el backend y `npx` en lugar de `npx.cmd`. Mantener ambas terminales abiertas mientras se usa la aplicación.

## Direcciones y cuenta demo

| Recurso | Dirección |
| --- | --- |
| Web React | http://127.0.0.1:5178/ |
| Estado de la API | http://localhost:8088/api/v1/salud |
| Swagger | http://localhost:8088/swagger-ui/index.html |
| Catálogo API | http://localhost:8088/api/v1/productos |

Cuenta ficticia del perfil demo: `admin@losmaestros.cl` / `DemoAdmin123!`. El registro público crea CLIENTE. ADMIN puede crear una cuenta VENDEDOR desde el panel.

H2 guarda la base en `backend/data` al ejecutar desde esa carpeta; no requiere instalar un servidor MySQL. Cada equipo tiene su propia base local. El ZIP y GitHub contienen código y datos de demostración, sin la base de nuestras pruebas. El perfil MySQL está preparado, pero requiere configuración y validación contra el servidor del equipo.

El token queda en sessionStorage y la sesión se restaura con `/auth/me` al recargar. La clave JWT local temporal cambia al reiniciar el backend: volver a iniciar sesión; los registros de la base se conservan. El carrito se guarda en localStorage.

La API predeterminada del frontend es `http://localhost:8088/api/v1`. Para cambiarla, copiar `.env.example` a `.env`, configurar `VITE_API_URL` y reiniciar Vite; el origen del navegador debe estar permitido por el CORS del backend.

## Pruebas

En una terminal del frontend:

```powershell
npx.cmd pnpm@11.25.0 test
npx.cmd pnpm@11.25.0 lint
npx.cmd pnpm@11.25.0 build
```

Con backend local demo iniciado, ejecutar `npx.cmd pnpm@11.25.0 test:e2e`. Los tests de navegador crean registros ficticios y conservan el historial según las bajas lógicas del negocio; utilizar una base local para revisión.

En una terminal del backend ejecutar `.\mvnw.cmd verify`. Los tests de integración usan H2 en memoria y no modifican la base local de la aplicación.

Consultar [RESULTADOS_PRUEBAS.txt](RESULTADOS_PRUEBAS.txt), [REVISION_MANUAL.md](REVISION_MANUAL.md) y [GUIA_PRESENTACION_FERRETERIA.txt](GUIA_PRESENTACION_FERRETERIA.txt).
