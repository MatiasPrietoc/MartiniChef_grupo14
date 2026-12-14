# MartiniChef - Examen Final DSY1105

**Estudiante:** Matías Prieto. **Equipo:** 14. **Versión:** 2.0.
Aplicación académica de cocina y aprendizaje para consultar recetas, compartir preparaciones y mantener un perfil personalizado.
Entrega individual. Trello excluido según la indicación comunicada por el estudiante para esta evaluación.

## Funcionalidades

- Registro, inicio y cierre de sesión mediante el backend Spring Boot.
- Recuperación de contraseña mediante un código privado entregado al registrarse. El código es de un solo uso: se reemplaza después de una recuperación.
- Edición del nombre, correo y dirección en el servidor, con caché local del perfil.
- Cuatro roles con privilegios diferentes, controlados tanto en la interfaz como en el backend.
- Catálogo local de recetas y contenidos de aprendizaje; CRUD de recetas de la comunidad mediante Retrofit.
- Publicaciones de ejemplo de JSONPlaceholder, separadas del backend propio.
- Cámara, selección de imágenes y almacenamiento privado de la foto, separado por cuenta en este dispositivo.
- Modo oscuro, escala de texto y preferencias persistentes mediante DataStore.
- Estados de carga, errores, reintento, confirmación de eliminación y animación de inicio.

## Roles

| Rol | Consultar | Crear | Editar | Eliminar | Administrar usuarios |
|---|---|---|---|---|---|
| Lector | Sí | No | No | No | No |
| Cocinero | Sí | Sí | Solo sus recetas | No | No |
| Moderador | Sí | Sí | Cualquier receta | Sí | No |
| Administrador | Sí | Sí | Cualquier receta | Sí | Sí |

El registro público siempre crea lectores. Solo un administrador puede asignar otro rol o desactivar una cuenta. No se puede desactivar ni degradar al último administrador activo. Los cambios de rol revocan las sesiones anteriores.

## Arquitectura y datos

Android utiliza Kotlin, Jetpack Compose, Material 3 y MVVM:

`CuentaScreen → CuentaViewModel → CuentaRepository → CuentaApiService → Spring Boot`.

Para recetas: `RecetasRemotasScreen → RecetasRemotasViewModel → RecetasRemotasRepository → RecetasApiService`.

El backend es una aplicación Spring Boot organizada en módulos de cuentas y recetas, con controladores, servicios, repositorios JPA, entidades y DTO. H2 persiste los datos en `data/martinichef_final.mv.db`.

| Local, en el dispositivo | Externo, en el backend |
|---|---|
| Preferencias visuales, foto por cuenta y caché del perfil | Usuarios, contraseñas derivadas con BCrypt, roles, recetas, propietario y sesiones |

El token de acceso permanece en memoria. Al cerrar la aplicación se debe iniciar sesión nuevamente. Los tokens del servidor vencen a las 12 horas; cierre de sesión, recuperación y cambio de privilegios los revocan. El código privado de recuperación se almacena como SHA-256, no como texto original.

Las clases de autenticación local del prototipo anterior fueron reemplazadas por `CuentaViewModel` y el backend. Las cuentas antiguas locales no se convierten automáticamente: hay que registrarlas en el servidor.

## Requisitos y ejecución

1. Android Studio, SDK 37 y un emulador o teléfono con Android 7.0/API 24 o superior.
2. Java 21 para Spring Boot. Android Studio administra el JDK de Gradle.
3. Descargar también el backend: https://github.com/MatiasPrietoc/MartiniChef-recetas-service
4. En el backend ejecutar `mvnw.cmd spring-boot:run` o iniciar `RecetasServiceApplication` desde IntelliJ.
5. La instalación académica inicial crea cuatro cuentas y una receta. Sus accesos aleatorios quedan únicamente en `Backend/data/administrador-inicial.txt`. No están escritos en este repositorio. En las siguientes ejecuciones se conserva la base de datos.
6. Abrir Android en Android Studio, sincronizar Gradle y ejecutar la configuración `app`.
7. Con emulador o teléfono USB conectado, establecer el túnel:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

La URL propia es `http://127.0.0.1:8080/`. Este HTTP está limitado a la demostración local mediante ADB; un despliegue público requiere HTTPS. No se necesita desplegar el backend en internet para la evaluación.

En el paquete de AVA se incluye un servidor compilado y un iniciador para simplificar el arranque. Java 21 debe estar instalado.

## Endpoints propios

| Método | Ruta | Función |
|---|---|---|
| POST | `/api/auth/registro` | Crear cuenta lectora y entregar código privado |
| POST | `/api/auth/login` | Verificar credenciales y entregar token |
| POST | `/api/auth/recuperar` | Restablecer contraseña con código y reemplazarlo |
| POST | `/api/auth/salir` | Revocar token actual |
| GET / PUT | `/api/cuenta` | Consultar / actualizar perfil autenticado |
| GET | `/api/usuarios` | Listar usuarios, solo administrador |
| PUT | `/api/usuarios/{id}/rol` | Asignar rol y estado, solo administrador |
| GET | `/api/recetas` | Listar recetas |
| GET | `/api/recetas/{id}` | Consultar receta |
| POST | `/api/recetas` | Crear receta según rol |
| PUT | `/api/recetas/{id}` | Editar según rol y propietario |
| DELETE | `/api/recetas/{id}` | Eliminar, solo moderador o administrador |

Las peticiones privadas utilizan `Authorization: Bearer <token>`. Respuestas principales: 200, 201, 204, 400, 401, 403, 404 y 409.

API pública externa: `GET https://jsonplaceholder.typicode.com/posts`, desde `RetrofitInstance` y `ApiService`. Sus publicaciones son datos de demostración, no recetas reales.

## Pruebas, cobertura y firma

Las configuraciones compartidas de `.run/` permiten elegir arriba en Android Studio:

- **Prueba unitaria de recetas:** solo la clase de pruebas del repositorio de recetas.
- **Todas las pruebas unitarias**.
- **Informe de cobertura**.
- **Generar APK firmada**.

También pueden ejecutarse `gradlew.bat :app:testDebugUnitTest` y `gradlew.bat :app:informeCobertura`.
Los resultados actuales y su alcance están en [VALIDACION_FINAL.md](docs/VALIDACION_FINAL.md).

APK firmado: [`app/release/app-release.apk`](app/release/app-release.apk).
Gradle usa `signingConfigs.entrega` y un `keystore.properties` local. La plantilla es `keystore.properties.example`.
La llave `Firma/martinichef_entrega.jks` se entrega en el paquete privado de AVA. Las contraseñas y el almacén privado no se publican en GitHub.

## Evidencias y entrega

- Android: https://github.com/MatiasPrietoc/MartiniChef_grupo14
- Backend: https://github.com/MatiasPrietoc/MartiniChef-recetas-service
- [Matriz de requisitos](docs/MATRIZ_REQUISITOS.md).
- [Guía de uso](docs/GUIA_RAPIDA.md).
- Informes actuales: `docs/evidencias/examen-final/`. Las evidencias anteriores conservadas en otras carpetas son históricas.
- El historial real de Git conserva los aportes y cambios del proyecto; no se reescribe para atribuir trabajo de otras personas.

En AVA se debe subir el proyecto y completar además el formulario individual con nombre completo, equipo 14 y MartiniChef. La entrega no queda realizada por generar un ZIP. Después del cierre no se debe modificar el repositorio entregado.
