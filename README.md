# MartiniChef — Grupo 14

Proyecto académico de la asignatura DSY1105 Desarrollo de Aplicaciones
Móviles, Duoc UC.

## Integrante actual

- Matías Prieto.

## Propuesta de solución

MartiniChef permite consultar recetas, revisar contenidos educativos
simulados, administrar un perfil y gestionar recetas propias mediante
una API REST desarrollada en Spring Boot.

La aplicación busca facilitar el acceso a preparaciones e información
introductoria de cocina mediante una interfaz móvil sencilla.

El proyecto corresponde a una simulación académica.

## Repositorios

- Aplicación Android:
  https://github.com/MatiasPrietoc/MartiniChef_grupo14

- Backend Spring Boot:
  https://github.com/MatiasPrietoc/MartiniChef-recetas-service


## Funcionalidades

### Presentación, registro e ingreso

- Presentación del logo con una transición de desvanecimiento.
- Registro de una cuenta local por dispositivo.
- Ingreso con el correo y la contraseña registrados.
- Validación de campos y mensajes de error.
- Cierre de sesión.

Para utilizar la aplicación por primera vez, se debe seleccionar
"Crear mi cuenta" y completar el registro.

No existen credenciales universales preinstaladas.
La autenticación utiliza almacenamiento local de Android.

### Inicio personalizado

- Saludo con el nombre del perfil guardado.
- Fotografía de perfil.
- Receta destacada con acceso a su preparación.
- Accesos a recetas, aprendizaje, datos personales y ajustes.
- Consejos de cocina con estado persistente y mensaje temporal.

### Datos personales

- Consulta del nombre, correo y dirección.
- Edición con validaciones.
- Guardado y cancelación de cambios.
- Actualización del nombre mostrado en el inicio.
- Conservación de la contraseña al modificar el perfil.

Si se cambia el correo, el siguiente ingreso debe realizarse
con el correo actualizado.

### Fotografía de perfil

- Selección de una imagen desde la galería.
- Captura mediante la aplicación de cámara.
- Solicitud del permiso de cámara cuando corresponde.
- Uso de FileProvider para la captura.
- Copia de la imagen al almacenamiento interno.
- Visualización de la misma fotografía en perfil e inicio.
- Recuperación de la fotografía después de reabrir la aplicación.

### Catálogo local de recetas

Incluye fotografías ilustrativas, tiempo de preparación,
ingredientes y pasos de las siguientes recetas:

- Pasta al tomate.
- Ensalada fresca.
- Crema de zapallo y zanahoria.
- Panqueques de avena y plátano.

### Recetas del servidor

Desde Recetas → Mis recetas del servidor se puede:

- Crear una receta.
- Consultar las recetas guardadas.
- Editar una receta existente.
- Eliminar una receta después de confirmar la acción.
- Reintentar la consulta si ocurre un error de conexión.

Los formularios incluyen validaciones en Android y en el backend.

Las recetas del catálogo local y las recetas del servidor
son conjuntos separados.

### Aprendizaje

- Filtros para consultar todos los contenidos, videos o cursos.
- Dos guías escritas de videos simulados.
- Dos cursos simulados con lecciones.
- Pantallas de detalle.
- Publicaciones de práctica obtenidas desde JSONPlaceholder.

Los contenidos educativos son demostraciones académicas.
No incluyen reproducción audiovisual ni certificaciones.

### Apariencia

- Paleta de colores relacionada con cocina.
- Modo día y modo noche.
- Tamaños de texto pequeño, normal y grande.
- Conservación de las preferencias.
- Diseños según el ancho disponible.
- Desplazamiento en pantallas con contenido extenso.

La comprobación del diseño en tablet está pendiente.

## Tecnologías

### Aplicación Android

- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Navigation Compose.
- ViewModel y AndroidViewModel.
- StateFlow y corrutinas.
- Retrofit y Gson.
- DataStore Preferences.
- Activity Result API.
- FileProvider.
- Coil.

### Backend

- Java 21.
- Spring Boot 4.0.10.
- Spring Web MVC.
- Spring Data JPA.
- Jakarta Validation.
- H2 con almacenamiento en archivo.
- Maven Wrapper.

### Pruebas y herramientas

- JUnit.
- Kotest.
- MockK.
- Robolectric.
- Coroutines Test.
- Pruebas de interfaz con Compose.
- JaCoCo.
- Git y GitHub.

## Arquitectura Android

| Paquete | Responsabilidad |
|---|---|
| model | Modelos utilizados por la aplicación |
| data | Persistencia local |
| data/model | Objetos intercambiados con las APIs |
| data/remote | Interfaces y conexiones Retrofit |
| repository | Acceso a catálogos y servicios remotos |
| viewmodel | Estado, validaciones y operaciones |
| ui/screens | Pantallas de Jetpack Compose |
| ui/components | Componentes visuales reutilizables |
| ui/theme | Colores, tema y tipografía |
| navigation | Rutas y navegación |

La interfaz observa los estados de los ViewModels y se actualiza
cuando cambian los datos.

## Arquitectura del backend

| Paquete | Responsabilidad |
|---|---|
| model | Entidad Receta y configuración de sus tablas |
| repository | Acceso a la base de datos mediante JPA |
| dto | Datos de entrada y salida de la API |
| service | Operaciones y transacciones del CRUD |
| controller | Endpoints HTTP |
| exception | Respuestas de error centralizadas |

## Persistencia

| Información | Almacenamiento |
|---|---|
| Cuenta y datos personales | UsuarioDataStore |
| Nombre del archivo de fotografía | PerfilDataStore |
| Archivo de fotografía | Almacenamiento interno de Android |
| Apariencia y escala de texto | AjustesDataStore |
| Estado de consejos | EstadoDataStore |
| Recetas del catálogo | Listas locales |
| Recetas creadas en el servidor | Base de datos H2 |

La contraseña local no se guarda como texto original.
Se deriva mediante PBKDF2 con una sal aleatoria.

Existe una clase FavoritosDataStore probada como almacenamiento,
pero la gestión de favoritos no está conectada a la interfaz actual.

## API externa

Servicio utilizado:

```text
https://jsonplaceholder.typicode.com/
```

| Método | Endpoint | Uso |
|---|---|---|
| GET | /posts | Publicaciones de práctica en Aprender |

Retrofit consulta el servicio y convierte la respuesta JSON
en objetos Kotlin mediante Gson.

La pantalla contempla estados de carga, éxito, lista vacía,
error y reintento.

## API REST propia

El backend de recetas se desarrolla con Spring Boot y utiliza
una base de datos H2 persistente.

| Método | Endpoint | Operación |
|---|---|---|
| GET | /api/recetas | Listar recetas |
| GET | /api/recetas/{id} | Consultar una receta |
| POST | /api/recetas | Crear una receta |
| PUT | /api/recetas/{id} | Actualizar una receta |
| DELETE | /api/recetas/{id} | Eliminar una receta |

### Datos de una receta

- Identificador generado por el servidor.
- Título.
- Descripción.
- Tiempo de preparación en minutos.
- Lista de ingredientes.
- Lista ordenada de pasos.

Ejemplo de petición para crear o actualizar:

```json
{
  "titulo": "Tostadas con palta",
  "descripcion": "Una preparación rápida.",
  "tiempoMinutos": 5,
  "ingredientes": [
    "2 rebanadas de pan",
    "1 palta"
  ],
  "pasos": [
    "Tostar el pan.",
    "Moler la palta y colocarla sobre el pan."
  ]
}
```

### Validaciones del backend

- Título obligatorio, con un máximo de 120 caracteres.
- Descripción obligatoria, con un máximo de 2000 caracteres.
- Tiempo de preparación entre 1 y 1440 minutos.
- Entre 1 y 100 ingredientes.
- Cada ingrediente admite hasta 500 caracteres.
- Entre 1 y 100 pasos.
- Cada paso admite hasta 2000 caracteres.
- Ingredientes y pasos sin textos vacíos.

Los errores de validación se devuelven como JSON con mensajes
asociados a los campos correspondientes.

### Respuestas HTTP

| Código | Significado |
|---|---|
| 200 | Consulta o actualización correcta |
| 201 | Receta creada |
| 204 | Receta eliminada |
| 400 | Datos inválidos o JSON incorrecto |
| 404 | Receta inexistente |

## Ejecutar el backend

1. Instalar Java 21.
2. Clonar el repositorio del backend:

```text
https://github.com/MatiasPrietoc/MartiniChef-recetas-service
```

3. Abrir en IntelliJ IDEA la carpeta que contiene pom.xml.
4. Esperar la descarga de dependencias.
5. Ejecutar RecetasServiceApplication.

También puede ejecutarse desde PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

El servidor utiliza el puerto 8080.

Para consultar las recetas desde el navegador del computador:

```text
http://localhost:8080/api/recetas
```

### Base de datos

La información se guarda en:

```text
./data/martinichef_recetas
```

La ruta es relativa al directorio de ejecución del backend.

La base de datos de desarrollo no se incluye en el repositorio.
Una copia nueva crea su propia base de datos al ejecutarse.

Las recetas se pueden crear desde la interfaz Android y se conservan
después de reiniciar el servidor.

## Ejecutar la aplicación Android

1. Clonar el repositorio Android.
2. Abrir el proyecto en Android Studio.
3. Instalar el SDK de compilación requerido, API 37.
4. Sincronizar Gradle.
5. Iniciar un emulador compatible.
6. Ejecutar el backend en IntelliJ.
7. Configurar el túnel ADB.
8. Ejecutar el módulo app.
9. Crear una cuenta local e iniciar sesión.
10. Entrar en Recetas → Mis recetas del servidor.

La aplicación tiene minSdk 24.

La primera sincronización necesita Internet para descargar
las dependencias. La consulta a JSONPlaceholder también
requiere conexión a Internet.

## Conexión entre Android y el backend local

La aplicación tiene configurada esta dirección:

```text
http://127.0.0.1:8080/
```

Para conectar el emulador con el servidor del computador:

```text
adb reverse tcp:8080 tcp:8080
```

En PowerShell, con el SDK en su ubicación habitual:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

Para comprobar la redirección:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse --list
```

Debe aparecer:

```text
tcp:8080 tcp:8080
```

Si el SDK está instalado en otra ubicación, se debe ajustar la ruta.

El backend debe permanecer ejecutándose.
Si se reinicia el emulador, puede ser necesario recrear el túnel.

network_security_config.xml permite las conexiones HTTP locales
de desarrollo declaradas en ese archivo.

## Pruebas unitarias

Se utilizan JUnit, Kotest, MockK, Robolectric y Coroutines Test.

Las pruebas cubren comportamientos de:

- Repositorios de publicaciones y recetas remotas.
- Catálogos locales y búsquedas por identificador.
- Estados de carga, éxito y error.
- Creación, edición y eliminación de recetas.
- Validaciones del formulario de recetas.
- Login y registro.
- Edición y cancelación de datos personales.
- Preferencias de apariencia.
- Estado y mensaje temporal de consejos.
- Recuperación y copia de archivos de fotografía.
- Persistencia mediante DataStore.
- Comprobación de credenciales.
- Conservación de la contraseña al editar los datos.

Última ejecución verificada:

- 73 pruebas unitarias.
- 0 fallos.

### Ejecutar las pruebas

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Informe de resultados:

```text
app/build/reports/tests/testDebugUnitTest/index.html
```

## Cobertura

Generar el informe de JaCoCo:

```powershell
.\gradlew.bat :app:informeCobertura --no-configuration-cache
```

Informe HTML:

```text
app/build/reports/jacoco/completo/index.html
```

Informe XML:

```text
app/build/reports/jacoco/completo.xml
```

### Resultado de las capas de lógica

En la última medición, el conjunto de los paquetes viewmodel,
repository y data obtuvo:

| Métrica | Cobertura |
|---|---|
| Instrucciones | 87,63 % |
| Líneas | 90,96 % |
| Ramas o decisiones | 70,14 % |

Los resultados conjuntos se calcularon sumando los contadores
cubiertos y no cubiertos de los tres paquetes en el XML de JaCoCo.

Estos porcentajes corresponden a esas capas de lógica.
No representan la cobertura de toda la aplicación.

El informe completo incluye pantallas, navegación y otros paquetes.
La cobertura de instrucciones del módulo completo es aproximadamente
20 %.

## Pruebas instrumentadas de interfaz

Se verificó PostScreen mediante pruebas de Compose:

- Visualización del título y contenido de una publicación.
- Visualización del mensaje de error.
- Ejecución de la acción Reintentar.

Ejecutar con un emulador conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest --no-configuration-cache
```

Informe:

```text
app/build/reports/androidTests/connected/debug/index.html
```

Las pruebas visuales de publicaciones no equivalen a una prueba
automática de todas las pantallas.

## APK firmado

Archivo generado:

```text
app/release/app-release.apk
```

Procedimiento utilizado:

```text
Build → Generate Signed App Bundle or APK → APK → release
```

Datos de la firma:

- Alias de la clave: martinichef.
- Certificado a nombre de Matías Prieto.
- País del certificado: CL.
- Firma APK Signature Scheme v2 verificada con apksigner.
- Tamaño aproximado del APK: 23,2 MB.

Para volver a firmar mediante el asistente se necesita la llave
original y sus contraseñas.

La comprobación de la firma no sustituye la prueba de instalación
y funcionamiento del APK release.

## Comprobaciones funcionales realizadas

- Registro e ingreso con una cuenta local.
- Rechazo de credenciales incorrectas.
- Consulta y edición de datos personales.
- Cancelación de cambios.
- Selección y conservación de la fotografía.
- Navegación entre las secciones.
- Cambio de apariencia y tamaño de texto.
- Consulta de publicaciones externas.
- Consulta de recetas del backend desde Android.
- Creación de recetas desde Android.
- Edición de recetas desde Android.
- Cancelación de la edición.
- Eliminación confirmada desde Android.
- Conservación de recetas después de reiniciar el backend.
- Rechazo de datos inválidos en la API.

## Alcance y limitaciones

- Una cuenta local por dispositivo.
- Sin autenticación remota.
- Sin recuperación de contraseña.
- Sin sincronización de cuentas entre dispositivos.
- Las recetas del servidor requieren el backend y el túnel local.
- El backend no separa las recetas por usuario.
- El servicio de recetas no implementa autenticación ni autorización.
- Los videos y cursos son contenidos académicos simulados.
- La gestión de favoritos no está conectada a la interfaz.
- Las fotografías del catálogo son ilustrativas.
- La comprobación del diseño en tablet está pendiente.
- La instalación y prueba final del APK release está pendiente.

## Recursos visuales

Gourmet.cl se utilizó como referencia de ideas visuales
relacionadas con cocina.

Se utilizó inteligencia artificial para generar imágenes
ilustrativas del proyecto.

## Evidencias de entrega

### Cobertura medida

![Informe de cobertura](docs/evidencias/cobertura.png)

[Abrir informe completo de JaCoCo](docs/evidencias/cobertura/index.html)

[Contadores originales de cobertura en XML](docs/evidencias/cobertura.xml)

### Pruebas unitarias

[Abrir informe original de las 73 pruebas unitarias](docs/evidencias/pruebas-unitarias/index.html)

### Generación y verificación de firma

![Generación del APK firmado](docs/evidencias/apk-firmado.png)

[Resultado de apksigner](docs/evidencias/verificacion-firma.txt)

### Consulta de recetas del backend desde Android

![Recetas del servidor en la aplicación](docs/evidencias/crud-recetas.png)

La prueba del APK instalado en un telefono fisico sigue pendiente.

La configuración y el procedimiento de firma se describen en
[FIRMA.md](docs/FIRMA.md).


### Firma configurada en Gradle

La configuracion `signingConfigs.entrega` de `app/build.gradle.kts`
lee el archivo local `keystore.properties` de la raiz del proyecto.
El archivo de contrasenas esta excluido de Git y del paquete de fuentes.

Para generar un APK firmado:

```powershell
.\gradlew.bat :app:assembleRelease
```

Resultado:

```text
app/build/outputs/apk/release/app-release.apk
```

Se comprobo la generacion desde Gradle y la firma v2 con apksigner.
Consultar [FIRMA.md](docs/FIRMA.md) para reproducir la configuracion.
La prueba de instalacion y funcionamiento en telefono fisico sigue pendiente.
