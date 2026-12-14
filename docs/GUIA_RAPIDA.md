# Uso de la versión del examen

1. Inicia Spring Boot y el emulador. Conecta el túnel ADB del puerto 8080.
2. Para probar un rol, abre `Backend/data/administrador-inicial.txt` en el paquete privado y utiliza su correo y contraseña. Los accesos son diferentes en cada instalación nueva.
3. Para crear una cuenta propia pulsa **Crear mi cuenta**. Guarda el código privado mostrado antes de volver al inicio de sesión.
4. Entra a **Recetas → Recetas de mi cocina** para las recetas del servidor. Los botones dependen del rol.
5. Como administrador entra a **Ajustes → Ver y editar mis datos → Administrar usuarios y roles**. Confirma los cambios. La cuenta afectada debe volver a iniciar sesión.
6. Para modificar el perfil entra a **Ajustes → Ver y editar mis datos**. Se guarda en el servidor y se actualiza la caché local.
7. En **Perfil**, toma una foto o selecciona una imagen. Las fotos se conservan localmente por cuenta. Las preferencias visuales pertenecen al dispositivo.
8. **Olvidé mi contraseña** solicita correo, código privado y nueva contraseña repetida. Guarda el nuevo código; el anterior ya no sirve.

## Ejecutar una prueba sin recordar comandos

En Android Studio abre el desplegable superior de configuraciones. Selecciona **Prueba unitaria de recetas** y pulsa el triángulo verde. Ejecuta los seis casos de `RecetasRemotasRepositoryTest`; no requiere servidor ni emulador.

Para cubrir todas las pruebas selecciona **Todas las pruebas unitarias**. Para JaCoCo selecciona **Informe de cobertura** y abre `app/build/reports/jacoco/completo/index.html`.

## Archivos que explican el funcionamiento

- `CuentaScreen.kt`: campos, mensajes y botones.
- `CuentaViewModel.kt`: estado, validaciones y acciones de cuenta.
- `CuentaRepository.kt`: acceso a datos remotos.
- `CuentaApiService.kt`: rutas REST de cuentas.
- `SesionActual.kt`: sesión de la aplicación en memoria.
- `BackendRetrofitInstance.kt`: conexión local y envío del token.
- `RecetasApiService.kt`: GET, POST, PUT y DELETE de recetas.
- `CuentaService.java`: reglas de cuentas y recuperación.
- `RecetaService.java`: reglas de propiedad y permisos de recetas.
- `SeguridadConfig.java` y `TokenFilter.java`: protección de rutas y autenticación.

## Si no conecta

Comprueba que Spring Boot siga activo, que exista un dispositivo conectado y que el túnel ADB esté configurado. `127.0.0.1` sin el túnel apunta al propio dispositivo, no al computador.

El inicio de sesión antiguo de una cuenta local fue sustituido. Una cuenta anterior debe registrarse en el servidor; su contraseña local no se migra.
