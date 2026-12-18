# YATris para Android

App nativa de Android que ejecuta el mismo `index.html` de la raíz del repositorio, empaquetado dentro de la APK. Funciona sin conexión y no pide permiso de Internet, así que no puede mostrar anuncios ni enviar datos.

## Cómo está armada

- Una sola `Activity` en Java (`MainActivity.java`) con un `WebView`, sin librerías externas.
- En cada compilación, Gradle copia `../index.html` a `app/src/main/assets/`. Los cambios al juego web llegan a la APK sin tocar nada de Android.
- Pantalla completa, orientación vertical y pantalla siempre encendida mientras se juega.
- Botón Atrás: en juego pausa; en pausa continúa; al terminar vuelve al menú; en el menú sale.
- Al cambiar de app o recibir una llamada, la partida se pausa sola.
- Requiere Android 8.0 (API 26) o superior.

## Compilar

**Con GitHub Actions (automático):** cada push a la rama `android` compila la APK y la publica en *Releases* como `YATris-N.apk`.

**En tu computadora:** con Android Studio, abrí la carpeta `android/`. Desde la terminal:

```
cd android
./gradlew assembleRelease
```

La APK queda en `app/build/outputs/apk/release/app-release.apk`.

## Firma

Sin configuración extra, la APK se firma con la clave de depuración de la máquina que compila. Se instala sin problemas, pero en GitHub Actions esa clave cambia en cada ejecución. Por eso, para instalar una versión nueva hay que desinstalar la anterior (y se pierden los récords).

Para que cada versión se instale encima de la anterior, creá una clave propia una sola vez:

```
keytool -genkeypair -v -keystore yatris.jks -alias yatris -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 yatris.jks
```

Después cargá estos cuatro secretos en GitHub, en *Settings → Secrets and variables → Actions*:

| Secreto | Valor |
|---|---|
| `YATRIS_KEYSTORE_BASE64` | la salida de `base64` |
| `YATRIS_KEYSTORE_PASSWORD` | la contraseña del keystore |
| `YATRIS_KEY_ALIAS` | `yatris` |
| `YATRIS_KEY_PASSWORD` | la contraseña de la clave |

Guardá `yatris.jks` en un lugar seguro y nunca lo subas al repositorio. Si lo perdés, no vas a poder publicar actualizaciones con la misma firma.
