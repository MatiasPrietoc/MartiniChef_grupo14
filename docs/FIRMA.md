# Firma reproducible de MartiniChef

## Configuracion actual

El proyecto utiliza `signingConfigs.entrega` en `app/build.gradle.kts`.
Gradle lee el archivo local `keystore.properties`, situado junto a
`settings.gradle.kts`. Ese archivo esta excluido de Git y del paquete
porque contiene contrasenas.

## Reproducir la firma desde los fuentes entregados

1. Copiar `keystore.properties.example` como `keystore.properties` en Android.
2. Completar localmente las dos contrasenas de la llave.
3. Mantener la llave en la carpeta Firma del paquete o ajustar storeFile.
4. Ejecutar desde la carpeta Android:

```powershell
.\gradlew.bat :app:assembleRelease
```

El ejemplo usa esta estructura de entrega:

```text
Android/
Firma/martinichef_entrega.jks
```

```properties
storeFile=../Firma/martinichef_entrega.jks
storePassword=COMPLETAR_LOCALMENTE
keyAlias=martinichef
keyPassword=COMPLETAR_LOCALMENTE
```

Si se utiliza una ruta absoluta de Windows en el archivo de propiedades,
se deben escapar los caracteres que lo requieran, por ejemplo C\:/ruta/llave.jks.

La llave original se creo sin extension. La copia de entrega tiene extension
`.jks` y exactamente los mismos bytes.

## Archivos generados

El resultado de Gradle se encuentra en:

```text
app/build/outputs/apk/release/app-release.apk
```

La copia conservada en el proyecto se encuentra en:

```text
app/release/app-release.apk
```

El paquete incluye ademas el APK firmado en su raiz.

## Comprobacion realizada

- Compilacion release completada desde Gradle.
- Firma comprobada con apksigner verify --verbose --print-certs.
- Firma v2 valida.
- Certificado de Matias Prieto, pais CL.

La salida original se encuentra en `evidencias/verificacion-firma.txt`.
La instalacion y prueba funcional del APK release en telefono fisico
sigue pendiente y no se presenta como realizada.
