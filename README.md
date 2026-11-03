# SOSPhone – Práctica de Intents y Activities (PMDM)

Aplicación Android desarrollada en Kotlin. El proyecto contiene tres Activities:

- `ConfigActivity`: pantalla inicial de configuración. Guarda el teléfono con `SharedPreferences` (`MisPrefs`, clave `telefono`). Valida que exista un número antes de continuar.
- `MainActivity`: menú principal con imagen identificativa, cuatro acciones y campo editable para introducir una URL.
- `LlamadaActivity`: muestra el teléfono recibido y permite iniciar la llamada.

## Requisitos cubiertos

| Requisito | Implementación |
|---|---|
| Configuración inicial + preferencias compartidas | `ConfigActivity.kt` usa `getSharedPreferences`, `putString` y `apply` |
| Paso de datos entre Activities | `Bundle` + `Intent.putExtras()` al abrir `MainActivity` y `LlamadaActivity` |
| Intents explícitos | `ConfigActivity → MainActivity`, `MainActivity → LlamadaActivity` y regreso a configuración |
| Flags | `FLAG_ACTIVITY_CLEAR_TOP` + `FLAG_ACTIVITY_SINGLE_TOP` en navegación interna |
| Intents implícitos | `ACTION_CALL`, `ACTION_VIEW`, `ACTION_SET_ALARM` y `ACTION_SENDTO` |
| Permiso de llamada | Comprobación por versión; solicitud en tiempo de ejecución desde API 23 |
| Alarma | `AlarmClock.ACTION_SET_ALARM`, hora calculada sumando dos minutos (incluye cambio de hora) |
| URL personalizada | El usuario puede editar la dirección web antes de abrir el navegador |
| Cuarta acción | Composición de correo con asunto y texto |

## Abrir y ejecutar

1. Descomprime el ZIP.
2. Abre la carpeta `SOSPhone` desde Android Studio (la carpeta que contiene `settings.gradle.kts`).
3. Espera a que termine la sincronización de Gradle.
4. Ejecuta en un emulador o dispositivo Android.

El `minSdk` se ha establecido en 21 para permitir probar la rama anterior a API 23. Para evaluar el permiso en tiempo de ejecución, utiliza además un dispositivo/emulador con API 23 o superior.

## Pruebas recomendadas para la entrega

1. Instala y abre la aplicación: debe aparecer la configuración inicial.
2. Introduce un teléfono de prueba y pulsa «Guardar y continuar».
3. Comprueba que se abre el menú principal y que el número se conserva al volver a configuración y reiniciar la app.
4. Abre «Llamar»: debe mostrarse el número recibido. En API 23+, acepta el permiso y comprueba que se abre la llamada del sistema. En API 21/22 comprueba la rama sin permiso en tiempo de ejecución.
5. Escribe `www.android.com` en el campo URL y abre la web.
6. Programa la alarma y comprueba la aplicación Reloj.
7. Abre el correo y comprueba que se prepara el mensaje.
8. Regresa a configuración y verifica que no se crean varias copias de las Activities.

**Importante:** realiza las llamadas únicamente a un número propio/de prueba y con autorización. En emuladores sin telefonía la acción puede no completarse; eso no sustituye la prueba en un teléfono físico.

## Guion breve para el vídeo demostrativo

Graba la pantalla mostrando, en este orden: configuración y guardado; menú principal y diseño; URL editable; creación de alarma; apertura del correo; paso de datos al Activity de llamada; diálogo de permiso en API 23+ y llamada; retorno a configuración. Repite la comprobación de llamada en API 21/22 (sin diálogo de permiso). Añade al final una toma breve del funcionamiento en un dispositivo físico.

## Publicar en GitHub

Desde la carpeta raíz del proyecto:

```bash
git init
git add .
git commit -m "Entrega SOSPhone"
git branch -M main
git remote add origin https://github.com/USUARIO/sosphone.git
git push -u origin main
```

Sustituye `USUARIO` por tu usuario y crea previamente el repositorio vacío en GitHub. No subas `local.properties`, contraseñas ni claves privadas.
\n
CORRECCIÓN DE ALARMA
La versión actualizada programa una alarma interna de SOSPhone para dentro de dos minutos mediante AlarmManager.
No necesita una aplicación Reloj compatible. En Android 13 o superior solicita permiso de notificaciones; si se deniega,
el sistema puede impedir que aparezca el aviso. El disparo usa una alarma no exacta para evitar el permiso especial
de alarmas exactas, por lo que el sistema puede retrasarla ligeramente durante restricciones de ahorro de batería.
