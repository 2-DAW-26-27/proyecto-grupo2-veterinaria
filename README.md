# ProyectoGrupal_cmr_jsc_rcg
## Proyecto Grupal Ana, Julio y Manuel
## Usuarios de ejemplo

Definidos en `data.sql`. La contraseña de todos es `password`.

| Email                 | Rol              |
|-----------------------|------------------|
| admin@veterinaria.com | ROLE_ADMIN       |
| vet@veterinaria.com   | ROLE_VETERINARIO |
| user@veterinaria.com  | ROLE_USER        |

También se puede crear una cuenta nueva desde `/register` (recibe `ROLE_USER`).

## Login con Facebook

Sin configurar esto, la aplicación funciona igual con el login normal y el botón de Facebook no aparece.

1. En [Meta for Developers](https://developers.facebook.com/) crea una app y añade el producto **Facebook Login**.
2. En *Valid OAuth Redirect URIs* añade:
   ```
   http://localhost:8080/login/oauth2/code/facebook
   ```
3. Copia el *App ID* y el *App Secret* de la app.
4. Añade estas líneas al `.env`:
   ```env
   OAUTH2_PROVIDERS=facebook
   FACEBOOK_CLIENT_ID=tu_app_id
   FACEBOOK_CLIENT_SECRET=tu_app_secret
   ```
5. Reinicia la aplicación.
