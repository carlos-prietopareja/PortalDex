# Ramas de PortalDex

- `main`: rama predeterminada en GitHub. Por ahora contiene la base inicial y el README.
- `develop`: implementación actual de la aplicación e integración de desarrollo.
- `feature/*` y `fix/*`: tareas de desarrollo y correcciones.

Cada tarea parte de una copia limpia de `develop`:

```sh
git switch develop
git pull --ff-only origin develop
git switch -c feature/short-description
```

Después de revisar los cambios, ejecutar las comprobaciones pertinentes y guardar un commit, se publica la rama y se integra en `develop` mediante una pull request.

El paso de `develop` a `main` se realiza cuando se decida entregar la versión estable. Cambiar la rama predeterminada de GitHub no integra el código automáticamente.

El README se publica en el repositorio. TECHNICAL_REQUIREMENTS.md y TECHNICAL_NOTES.md son documentos personales excluidos de Git.
