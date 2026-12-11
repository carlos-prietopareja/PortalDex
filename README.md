# PortalDex

Aplicación Android para buscar personajes de Rick y Morty y consultar su detalle. Desarrollada con Kotlin y Jetpack Compose.

La implementación actual está en la rama [develop](https://github.com/carlos-prietopareja/PortalDex/tree/develop). `main` es la rama predeterminada del repositorio y todavía conserva la base inicial.

## Ejecutar

1. Clonar el repositorio y seleccionar `develop`:
   ```sh
   git clone --branch develop https://github.com/carlos-prietopareja/PortalDex.git
   ```
2. Abrir la carpeta en Android Studio y sincronizar Gradle con JDK 17 y Android SDK 37.
3. Ejecutar `app` en un emulador o dispositivo con Android 7.0 (API 24) o superior. Se necesita Internet para consultar la API y cargar las imágenes.

## Funcionamiento

- Búsqueda por nombre con listado de foto, nombre y especie.
- Detalle con foto, nombre, especie y estado.
- Estados de carga, búsqueda sin resultados y error con reintento.
- Interfaz en español y tema claro. Se consulta la primera página de resultados, sin paginación.

## API y decisiones

API pública: [Rick and Morty](https://rickandmortyapi.com/documentation).

- **Arquitectura:** un módulo `app` con paquetes Data, Domain y Presentation. Domain define modelos, repositorio y casos de uso; Data obtiene los datos; Presentation contiene Compose y los ViewModels. Las dependencias se conectan por constructor.
- **Cancelación:** al cambiar el texto se cancela la búsqueda anterior y se limpian sus resultados. Se esperan 300 ms antes de consultar para agrupar pulsaciones y solo se publica la respuesta de la búsqueda vigente.
- **Caché:** en memoria, por texto sin espacios en los extremos e ignorando mayúsculas, durante tres minutos. Una entrada válida evita la red; al caducar se consulta y actualiza. La caché de imágenes es independiente.

## Pruebas

En `develop` hay 15 pruebas unitarias: 3 de Domain con repositorio mockeado, 3 de caché en Data y 9 opcionales de ViewModels. Usan JUnit, MockK y tiempo controlado, sin Internet ni esperas reales.

Desde la raíz, en PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

En macOS/Linux se utiliza `./gradlew`.
