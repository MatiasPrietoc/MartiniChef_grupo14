# Validación de la versión final 2.0

## Resultados automáticos

- Android: **91 pruebas unitarias, 0 fallos**.
- Backend: **13 pruebas, 0 fallos**, incluyendo 11 pruebas HTTP de integración.
- Android: compilación debug y release, APK firmado y lintDebug completados sin errores.
- Backend: compilación y empaquetado Maven completados.
- Verificación de firma APK: esquema v2 válido, certificado de Matias Prieto.

| Clase Android | Pruebas | Fallos |
|---|---:|---:|
| PersistenciaLocalTest | 6 | 0 |
| ExampleUnitTest | 1 | 0 |
| RolesTest | 4 | 0 |
| CatalogosRepositoryTest | 6 | 0 |
| CuentaRepositoryTest | 9 | 0 |
| PostRepositoryTest | 1 | 0 |
| RecetasRemotasRepositoryTest | 6 | 0 |
| CuentaViewModelTest | 31 | 0 |
| PerfilViewModelTest | 8 | 0 |
| PostViewModelTest | 2 | 0 |
| PreferenciasViewModelsTest | 11 | 0 |
| RecetasRemotasViewModelTest | 6 | 0 |

## Alcance de JaCoCo

Cobertura conjunta de los paquetes `viewmodel`, `repository` y `data` de persistencia local:

- Instrucciones: **86.13 %**.
- Líneas: **89.32 %**.
- Ramas: **70.22 %**.

El módulo completo tiene 19.33 % de instrucciones cubiertas. Los porcentajes anteriores no son cobertura de toda la aplicación ni de toda la interfaz. El informe completo conserva todos los paquetes; el resumen identifica expresamente las capas de lógica medidas. Las pruebas de roles también comprueban la política del modelo; las pruebas HTTP verifican su aplicación en el servidor real.

## Comprobaciones contra el backend en ejecución

Ingresaron las cuatro cuentas iniciales. Se verificó consulta de recetas, creación y edición como cocinero, rechazo de creación como lector, rechazo de eliminación como cocinero, eliminación como moderador, respuesta 404 posterior y cierre de sesiones. JSONPlaceholder respondió 200 con 100 publicaciones. Detalle: `verificacion-api.json`.

## Comprobaciones pendientes y alcance

- El Pixel 9a original se recuperó mediante arranque en frío, conservando sus datos. Android Studio instaló la versión debug y abrió MainActivity. La pantalla de acceso se comprobó visualmente, sin cierres registrados en AndroidRuntime. El túnel ADB al backend está activo. Evidencia: `Pixel_9a_MartiniChef_ejecutandose.png`.
- Falta comprobar visualmente la instalación del APK release, cámara, galería y recorridos completos en un emulador operativo o teléfono físico. No se presentan estas comprobaciones como aprobadas.
- La autenticación anterior de una cuenta local fue sustituida; sus clases y pruebas obsoletas se retiraron. Las cuentas se registran ahora en el backend. Las preferencias visuales y la caché siguen siendo locales.
- El sistema es una demostración académica local mediante ADB; no un despliegue público de producción.
- La subida a AVA y el formulario individual siguen siendo acciones de entrega que deben completarse antes del cierre.

## Huella del APK

SHA-256: `5dc266f7ecc61e64a36ea5ffcd69e7a9cc9670389fe2f452b514bf76d8c4975d`.

Los informes anteriores fuera de `examen-final` pertenecen a entregas previas y no describen esta versión.
