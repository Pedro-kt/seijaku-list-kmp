# Firebase

Configuración del proyecto `seijaku-list`: reglas de seguridad y Cloud Functions.

## Cloud Function `deleteUserData`

Se dispara cuando se elimina un usuario de Firebase Authentication, ya sea desde la app o a mano desde la consola, por ejemplo para atender una solicitud de eliminación recibida por la web. Borra:

- `users/{uid}` en Firestore con todas sus subcolecciones (borrado recursivo).
- Todos los archivos bajo `userProfiles/{uid}/` en Storage.

La app ya borra estos datos antes de eliminar la cuenta. La función es la red de seguridad del servidor.

## Despliegue

Requiere el plan Blaze y Firebase CLI (`npm i -g firebase-tools`, `firebase login`).

```bash
cd firebase
npm --prefix functions install
firebase deploy --only functions
```

Las reglas versionadas son una copia exacta de las vigentes en la consola. Antes de desplegarlas con `firebase deploy --only firestore:rules,storage`, verifica que sigan coincidiendo.

La función corre con la cuenta de servicio `seijaku-list@appspot.gserviceaccount.com` (definida en `runWith`), porque la cuenta por defecto de Compute no existe en el proyecto. Esa cuenta necesita permisos de borrado en Firestore y Storage (rol Editor, o Cloud Datastore User + Storage Object Admin). `--force` es necesario en el primer despliegue por `failurePolicy: true`.

## Verificación

1. Crea un usuario de prueba con datos e imágenes.
2. Elimínalo desde Authentication en la consola.
3. Revisa que `users/{uid}` y `userProfiles/{uid}/` ya no existan, y los logs con `firebase functions:log`.
