# PortalDex

PortalDex es una app Android para buscar personajes de Rick y Morty y ver sus datos. Está hecha con Kotlin y Jetpack Compose y utiliza la [API pública de Rick and Morty](https://rickandmortyapi.com/documentation).

## Cómo ejecutarla

1. Clona el repositorio:
   ```sh
   git clone https://github.com/carlos-prietopareja/PortalDex.git
   ```
2. Abre el proyecto en Android Studio y sincroniza Gradle. Necesitas JDK 17 y Android SDK 37.
3. Ejecuta `app` en un emulador o móvil con Android 7.0 (API 24) o superior.

La app necesita Internet para consultar la API y cargar las fotos.

## Qué puedes hacer

Escribe un nombre para buscar personajes. El listado muestra su foto, nombre y especie; al pulsar uno se abre el detalle con su nombre, especie y estado. También puedes borrar la búsqueda o reintentar si falla una consulta.

La interfaz está en español y usa un tema claro. Por sencillez, se muestra la primera página de resultados, sin paginación.

## Cómo está organizada

El proyecto tiene un módulo `app`, dividido en tres capas: **Domain** define los modelos y casos de uso, **Data** se encarga de la API y la caché, y **Presentation** contiene las pantallas Compose y los ViewModels. Las dependencias se pasan por constructor.

Al cambiar el texto, se cancela la búsqueda anterior y se limpian sus resultados. Antes de consultar se esperan 300 ms para agrupar las pulsaciones. Solo se muestra la respuesta de la búsqueda actual.

Los resultados se guardan en memoria durante **tres minutos**, por nombre buscado, ignorando mayúsculas y espacios de los extremos. Si siguen siendo válidos, se reutilizan sin consultar la red; si han caducado, se vuelven a pedir y se actualizan. Las fotos tienen su propia caché con Coil.

## Pruebas

Hay 15 tests unitarios: 3 de Domain con repositorio simulado, 3 de caché en Data y 9 de ViewModels. Usan JUnit, MockK y tiempo controlado, sin conexión a Internet ni esperas reales.

Para compilar, ejecutar los tests y revisar Lint desde PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

En macOS/Linux, usa `./gradlew`.
