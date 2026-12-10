# Flujo Git de PortalDex

## Ramas
- `main`: versión estable o de producción. Recibe cambios verificados desde `develop`.
- `develop`: rama de integración de las tareas. Punto de partida para cada feature.
- `feature/descripcion-corta`: una rama temporal por tarea, con minúsculas y guiones; por ejemplo `feature/busqueda-personajes`.

## Crear una tarea
Desde una copia de trabajo limpia:
```sh
git switch develop
git switch -c feature/busqueda-personajes
```
Con un remoto ya configurado, actualizar primero `develop` desde ese remoto cuando proceda.

## Guardar el trabajo
Revisar y seleccionar los archivos de la tarea:
```sh
git status
git add <archivos-de-la-tarea>
git diff --cached
git commit -m "feat: añadir búsqueda de personajes"
```

## Integrar la tarea
Tras ejecutar las verificaciones adecuadas y con la copia de trabajo limpia:
```sh
git switch develop
git merge --no-ff feature/busqueda-personajes
```
Si hay conflictos, resolverlos y verificar antes de finalizar el merge. La rama de feature se puede eliminar con `git branch -d feature/busqueda-personajes` cuando ya esté integrada y no se necesite.

## Pasar una versión estable a producción
```sh
git switch main
git merge --no-ff develop
git switch develop
```
No hacen falta ramas release ni hotfix para este proyecto sencillo. Los merges conservan un punto visible de integración mediante `--no-ff`.

## GitHub
El remoto se llama `origin`. Una vez enlazado el repositorio correcto, publicar `main`, `develop` y las features que se quieran compartir. Las ramas se suben con `git push -u origin <rama>`; crear ramas localmente no las publica.
No se han configurado protecciones de GitHub ni automatizaciones de despliegue. `main` representa producción; no implica que la app se haya publicado.
