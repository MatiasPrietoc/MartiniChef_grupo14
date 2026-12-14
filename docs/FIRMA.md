# Firma de la versión 2.0

Gradle carga el archivo local `keystore.properties`. La configuración `entrega` se aplica a `release`.
La llave privada se conserva fuera del repositorio público y se incluye en `Firma/martinichef_entrega.jks` del paquete privado de AVA.

En Android Studio: Build → Generate Signed App Bundle or APK → APK → Choose existing → elegir la llave → completar contraseñas y alias → Next → release → Create.

También está disponible la configuración compartida **Generar APK firmada**.
Salida: `app/build/outputs/apk/release/app-release.apk`; copia entregable: `app/release/app-release.apk`.

Para reproducir la firma en otra máquina, usar `keystore.properties.example`, ajustar la ruta a la llave y completar las contraseñas localmente. Para ejecutar y probar el código basta la configuración debug; la llave release no es necesaria.

La verificación de apksigner se adjunta en las evidencias actuales. Comprobar la firma no equivale a haber probado todos los recorridos en un teléfono físico.
