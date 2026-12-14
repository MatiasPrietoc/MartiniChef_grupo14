# Matriz del encargo final

| Requisito | Implementación o evidencia |
|---|---|
| Contexto | Cocina, recetas y contenidos de aprendizaje de MartiniChef |
| POO y arquitectura | ViewModels derivados de ViewModel/AndroidViewModel, estados sellados, interfaces Retrofit/JpaRepository y capas MVVM |
| Formularios y validaciones desacopladas | CuentaViewModel y RecetasRemotasViewModel; @Valid y restricciones del backend |
| Cuatro roles con privilegios distintos | Rol, CuentaService, RecetaService, interfaz adaptada y pruebas HTTP de autorizaciones |
| Login y registro | CuentaScreen + CuentaViewModel + endpoints de cuentas |
| Recuperación | Código privado, cambio de contraseña, rotación del código y revocación de sesiones |
| Perfil editable | GET/PUT /api/cuenta y caché local |
| Recursos nativos | Cámara, selección de imágenes y almacenamiento privado, con FileProvider |
| Persistencia local | DataStore: ajustes, estado, caché del perfil y nombre de foto por cuenta |
| Persistencia externa | H2: usuarios, roles, sesiones y recetas con propietario |
| CRUD desde la UI | RecetasRemotasScreen y RecetasApiService |
| API externa | JSONPlaceholder /posts, con pantalla propia de publicaciones de práctica |
| Gestión de estado | StateFlow, corrutinas y estados de carga/error/éxito |
| Animaciones | Intro y progreso durante operaciones |
| Pruebas y cobertura | Informes actuales en docs/evidencias/examen-final |
| APK firmado | app/release/app-release.apk, configuración Gradle y llave en el paquete privado |
| GitHub | Dos repositorios públicos, historial y ramas del examen |
| Trello | Excluido por indicación comunicada por el estudiante |
| AVA | Requiere subir el proyecto y completar el formulario individual antes del cierre |

La existencia del código no sustituye la demostración de cámara, galería y navegación en el dispositivo final. El estado de verificación distingue esas comprobaciones de las pruebas automáticas.
