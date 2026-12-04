# SanGuoSha — Cliente Android WebView no oficial

**Un contenedor Android WebView para el juego de navegador oficial SanGuoSha, desarrollado con Kotlin y Jetpack Compose.** Pensado para aprendizaje y uso personal, con una interfaz horizontal e inmersiva.

> **Proyecto no oficial.** No está afiliado, autorizado ni respaldado por los operadores del juego. No incluye servidores del juego ni una versión sin conexión.

**Idiomas de la documentación:** [English](../../README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja-JP.md) · [한국어](README.ko-KR.md) · **Español** · [Français](README.fr-FR.md)

## Descargar el APK

Descarga el APK de la versión preliminar para uso personal desde la sección **Assets** de [GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal).

## Descripción general

| Campo | Información |
| --- | --- |
| Aplicación | SanGuoSha (三国杀) |
| Tipo | Contenedor Android WebView no oficial |
| Tecnologías | Kotlin, Jetpack Compose, Material 3 |
| Motor web | Android System WebView |
| Sitio del juego | [www.sanguosha.com](https://www.sanguosha.com/) |
| Android mínimo | Android 7.0 (API 24) |
| Versión configurada | `versionName = "1.0"`, `versionCode = 1` |
| ID de aplicación | `com.aistudio.sanguosha.webapp` |

## Funciones

- **Acceso al sitio oficial:** carga el juego web en WebView y deriva los enlaces externos a Android cuando corresponde.
- **Pantalla horizontal e inmersiva:** experiencia de juego a pantalla completa.
- **Inicio personalizado de Fox:** animación breve y presentación alternativa si falla el vídeo.
- **Aviso y preferencias:** aviso inicial y opción local para no volver a mostrarlo.
- **Sesión web:** cookies, DOM Storage y caché predeterminada; la permanencia del inicio de sesión también depende del sitio web.
- **Gestión del ciclo de vida:** controla temporizadores y trata de pausar o reanudar elementos HTML `<audio>` / `<video>` al cambiar entre primer plano y segundo plano. No garantiza controlar todo el audio Web Audio o los iframes.
- **Tratamiento de errores:** diferencia fallos de red, certificados SSL y cierre del proceso Renderer.
- **Recuperación del Renderer:** en versiones compatibles de Android, descarta el WebView fallido y crea una nueva sesión cuando el usuario pulsa «Recargar».
- **Navegación:** permite retroceder en el historial y confirmar la salida con dos pulsaciones desde la raíz.

**Aviso:** recargar tras un fallo del Renderer puede hacer perder una partida que todavía no se haya guardado.

## Arquitectura

Una sola `MainActivity` con pantallas Compose y un `WebView` integrado mediante `AndroidView`. `WebViewLifecycleCoordinator` gestiona el ciclo de vida, las respuestas JavaScript asíncronas y la liberación de recursos; `GameWebViewSessionManager` gestiona los identificadores de sesión y los estados de error y recuperación. Se incluyen pruebas JUnit/Robolectric y dependencias de Roborazzi.

Archivos principales: `MainActivity.kt`, `ui/screens/GameScreen.kt`, `FoxStartupScreen.kt`, `DisclaimerScreen.kt`, `ui/components/ErrorOverlay.kt`, `WebViewLifecycleCoordinatorTest.kt`.

## Compilación y uso

1. Instala Android Studio y configura versiones compatibles de Android SDK, JDK y Gradle.
2. Clona el repositorio:

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. Abre el proyecto en Android Studio y sincroniza Gradle.
4. Verifica la configuración local de firma de Debug.
5. Conecta un dispositivo Android 7.0+ con depuración USB y ejecuta la variante **Debug**. Se necesita Internet para acceder al sitio oficial.

En macOS/Linux o una consola compatible:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows:** el repositorio incluye `gradlew`, pero actualmente no `gradlew.bat`. Puedes utilizar las tareas Gradle de Android Studio o una consola compatible.

**Firma:** la variante Debug utiliza un `debug.keystore` en la raíz del proyecto, excluido de Git. Un clon nuevo puede necesitar una configuración local de la clave. Para actualizar una instalación sin desinstalarla, mantén el mismo ID de aplicación y certificado de firma. No subas claves ni contraseñas al repositorio.

El proyecto está orientado principalmente a las compilaciones **Debug para uso personal**.

## Desarrollo y limitaciones

| Etapa | Trabajo |
| --- | --- |
| 1 | Ciclo de vida, audio en segundo plano y limpieza del WebView |
| 2 | Eliminación de dependencias Gradle innecesarias |
| 3A | Observaciones y muestras de memoria en OPPO K13 Turbo |
| 3B | Recuperación del Renderer, aislamiento de sesiones y reintentos |

Una comparación local de la etapa 2 indicó que el APK Debug pasó de **21,72 MiB a 16,04 MiB** (aprox. **26,12 %** menos). No es un tamaño garantizado ni una prueba de compatibilidad en otros dispositivos.

Commit de referencia: [`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa).

La aplicación depende del sitio oficial, de Internet y de Android System WebView. `onRenderProcessGone()` está disponible desde API 26; Android API 24–25 no dispone de la misma devolución de llamada de recuperación.

**Los idiomas indicados corresponden solo a la documentación de GitHub; la interfaz Android no se ha traducido a estos idiomas.**

**Aviso legal:** este proyecto no es oficial ni está asociado con los titulares u operadores de SanGuoSha. Las marcas, imágenes y contenidos web pertenecen a sus respectivos titulares. Respeta las condiciones del sitio y la legislación aplicable. El repositorio no incluye actualmente un archivo `LICENSE`: el acceso público al código no supone permiso de redistribución.
