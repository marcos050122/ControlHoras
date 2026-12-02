# Control de horas (Android)

App para marcar los días y horas trabajadas por quincena. Todo se guarda en el teléfono.

## Publicar una versión nueva
1. Cambia la app en `app/src/main/assets/index.html`.
2. Agrega la versión a la lista `CHANGELOG` de ese archivo y la sección en `CHANGELOG.md`.
3. Sube los cambios y una etiqueta con el número, por ejemplo `v1.2.0`.
4. GitHub compila el APK firmado y crea la versión (pestañas Actions y Releases).
5. En el teléfono: menú de perfil > Actualizaciones > Descargar e instalar.

## Llave de firma
Todas las versiones se firman con la misma llave, así cada una se instala encima de la
anterior sin borrar datos. La llave no está en este repositorio:
- En GitHub: secretos `KEYSTORE_BASE64` y `KEYSTORE_PASSWORD` (Settings > Secrets and variables > Actions).
- En tu PC: `release.keystore` y `keystore.properties` en la carpeta del proyecto (ignorados por git).
Guarda una copia de la llave: si se pierde, habría que reinstalar la app desde cero.
