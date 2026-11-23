# Firma de MartiniChef

El APK de entrega es `app/release/app-release.apk`.
La firma se creó con el asistente de Android Studio, seleccionando APK
y la variante release. El alias utilizado es `martinichef`.

La llave original de esta entrega se creó con el nombre
`martinichef_entrega`, sin extensión. En el paquete de entrega se incluye
una copia idéntica con el nombre `martinichef_entrega.jks`.
Cambiar el nombre no altera su contenido ni sus claves.

## Volver a generar con el asistente

1. Abrir el proyecto Android.
2. Seleccionar Build > Generate Signed App Bundle or APK.
3. Seleccionar APK y el módulo app.
4. Elegir Choose existing y seleccionar la llave de esta entrega.
5. Introducir localmente la contraseña del almacén y la de la clave.
6. Seleccionar el alias martinichef.
7. Elegir release y generar el APK.

Las contraseñas no se incluyen en los documentos ni en el repositorio.

## Comprobación realizada

Se ejecutó apksigner verify --verbose --print-certs sobre el APK de entrega.
El resultado fue Verifies y la firma v2 resultó válida.
El certificado identifica a Matías Prieto, país CL.

Consultar evidencias/verificacion-firma.txt para la salida original.

## Estado

La firma está verificada. La instalación y comprobación funcional de esta
versión release en teléfono físico está pendiente.
La configuración Gradle de firma mediante propiedades locales sigue pendiente;
el procedimiento reproducible disponible es el asistente descrito arriba.
