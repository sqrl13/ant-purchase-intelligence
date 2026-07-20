# Runbook de publicación de ANT

Este documento separa las tareas reproducibles del repositorio de las decisiones que requieren titular, proveedor o revisión profesional.

## 1. Preparar producción

1. Elegir un dominio HTTPS para la API.
2. Crear PostgreSQL administrado, copias de seguridad, alertas y un procedimiento de restauración.
3. Configurar en el gestor de secretos del hosting: `DATABASE_URL`, `OPENAI_API_KEY`, `AUTH_JWT_SECRET` (32+ caracteres) y `SYNC_ENCRYPTION_KEY_BASE64` (32 bytes codificados en Base64).
4. Configurar los valores legales reales definidos en [`backend/.env.example`](../backend/.env.example). En producción no se permiten `example.invalid`, `UNPUBLISHED` ni una lista CORS vacía.
5. Desplegar `backend/`. El contenedor aplica migraciones con checksum antes de iniciar la API.
6. Comprobar `GET /health` y `GET /ready`. El segundo debe devolver HTTP 200 solo cuando PostgreSQL está disponible.
7. Publicar y verificar las tres páginas externas: `/legal/privacy`, `/legal/terms` y `/legal/delete-account`.

No usar `docker-compose.yml` como despliegue de producción: es un entorno local reproducible.

## 2. Validar staging

> Compatibilidad de herramientas: esta versión usa AGP 9.2 con el DSL legado
> y KAPT de forma explícita. Antes de actualizar a AGP 10, migra Room y Hilt a
> KSP, elimina `android.builtInKotlin=false` y `android.newDsl=false` de
> `gradle.properties`, y migra los módulos KMP de `com.android.application` /
> `com.android.library` a la estructura KMP para AGP 9. El APK de `app` se
> valida con esta configuración; esta migración es una tarea de mantenimiento
> antes de la siguiente generación de herramientas, no una sustitución de los
> gates de publicación de esta versión.

1. Registrar una cuenta de prueba y comprobar que requiere aceptar la versión legal configurada.
2. Subir los tickets privados autorizados del corpus y revisar campos, totales, duplicados y cobertura entre páginas.
3. Probar login, refresh, exportación, eliminación, backup y restauración desde dos dispositivos.
4. Comprobar que un origen no incluido en `ALLOWED_ORIGINS` recibe HTTP 403 y que los orígenes permitidos reciben cabeceras CORS correctas.
5. Probar indisponibilidad de PostgreSQL: `/health` debe seguir vivo y `/ready` debe devolver HTTP 503.

## 3. Generar el AAB firmado

1. Crear una clave de subida única:

   ```powershell
   .\scripts\create-upload-key.ps1 -KeystorePath C:\secure\ant-upload.jks -DistinguishedName 'CN=ANT, OU=Mobile, O=YOUR_ENTITY, C=ES'
   ```

2. Crear `keystore.properties` desde `keystore.properties.example`; no incluirlo en Git.
3. Copiar `scripts/release-env.example.ps1` como `scripts/release-env.ps1`, reemplazar valores y cargarlo:

   ```powershell
   . .\scripts\release-env.ps1
   .\scripts\verify-production.ps1
   ```

4. Guardar el SHA-256 mostrado por el script junto con el AAB. El script ejecuta tests, lint, comprobación de firma y genera `app/build/outputs/bundle/release/app-release.aab`.

## 4. Play Console

1. Activar Play App Signing con la clave de subida creada.
2. Completar ficha, email de soporte, categoría, clasificación de contenido y la declaración de seguridad de datos usando [`legal/PLAY_DATA_SAFETY.md`](../legal/PLAY_DATA_SAFETY.md).
3. Usar las URLs HTTPS de privacidad, términos y eliminación externa ya desplegadas.
4. Subir primero a prueba interna, después cerrada y finalmente producción. Cada promoción exige revisar crashes, ANR, fallos de OCR y solicitudes de soporte.

## 5. Gates que no se pueden automatizar

- Revisión jurídica de los documentos y de proveedores/transferencias.
- Tickets reales consentidos, anonimizados y revisados por dos personas.
- Prueba con TalkBack, tamaño de fuente extremo y personas usuarias de tecnologías de asistencia.
- Decisión del responsable sobre retención, respuesta a derechos, soporte y gestión de incidentes.
