# NOVA PDF para Android

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** es un lector de PDF y biblioteca de documentos para Android, desarrollado con Kotlin y Jetpack Compose. Está diseñado para abrir, leer, organizar, marcar páginas y llevar el seguimiento de documentos directamente en el dispositivo, sin crear una cuenta ni subir archivos a la nube.

**Leer este README en otro idioma:** [English](README.md) · [简体中文](README.zh-CN.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [Português](README.pt.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md) · [Bahasa Indonesia](README.id.md)

## Funciones disponibles en esta versión

- Importación de PDF mediante el selector de documentos de Android.
- Apertura de PDF recibidos desde otras aplicaciones mediante «Abrir con» o «Compartir».
- Renderizado de páginas con el `PdfRenderer` nativo de Android y carga bajo demanda.
- Zoom mediante gesto de pellizco.
- Biblioteca local persistente con nombre, tamaño, páginas, fecha de apertura y progreso de lectura.
- Cambio del **nombre visible dentro de NOVA PDF** desde el menú de cada documento. El nombre queda guardado en Room y se conserva al reiniciar la aplicación. El archivo original no se renombra ni modifica.
- Favoritos, búsqueda por nombre, marcadores de página y notas privadas.
- Recuperación de la última página leída.
- Búsqueda de texto dentro del PDF en Android 15 (API 35) o posterior.
- Creación de un PDF nuevo a partir de una o varias imágenes.
- Compartir documentos mediante el menú del sistema Android.
- Temas claro, oscuro y del sistema.
- Selector de idioma con 11 idiomas: español, inglés, chino simplificado, hindi, árabe, francés, portugués, bengalí, ruso, urdu e indonesio. También permite usar el idioma del sistema.
- Funcionamiento local: la aplicación no sube los PDF a servidores.

## Estado del proyecto

Este repositorio contiene una primera versión con la estructura y las funciones indicadas arriba. **Todavía no implementa todos los requisitos de la especificación original**. En esta versión no están disponibles el lápiz, resaltado y otras anotaciones visuales, la inserción de anotaciones dentro del PDF, OCR, escáner con cámara, unión/división/compresión, reorganización de páginas, edición de formularios, firmas ni edición avanzada. La aplicación no presenta estas funciones como herramientas operativas.

Se verificaron la compilación del APK de depuración y las pruebas unitarias. La aplicación todavía no se ha validado en un emulador ni en un dispositivo Android físico; haz esa comprobación antes de publicar una versión.

## Tecnologías

- Kotlin, Jetpack Compose y Material 3.
- Arquitectura de presentación MVVM.
- Navigation Compose.
- Room para metadatos, marcadores y notas locales.
- DataStore para preferencias de tema, animaciones e idioma.
- Android Storage Access Framework para seleccionar archivos.
- `PdfRenderer` de Android para visualizar páginas PDF.
- `PdfDocument` de Android para crear PDF desde imágenes.
- AndroidX AppCompat para seleccionar el idioma de la aplicación.

## Requisitos

- Android Studio compatible con el Android Gradle Plugin configurado en el proyecto.
- JDK 17 o posterior.
- Android SDK Platform 37.1.
- Android 8.0 (API 26) o posterior.
- Conexión a Internet para la primera sincronización de Gradle y descarga de dependencias.

## Abrir y ejecutar

1. Clona o descarga el repositorio.
2. Abre en Android Studio la carpeta `NovaPDF`, que contiene `settings.gradle.kts`.
3. Instala Android SDK Platform 37.1 si el IDE lo solicita.
4. Espera a que termine la sincronización de Gradle.
5. Ejecuta la configuración `app` en un emulador o dispositivo Android conectado.

En Windows, genera un APK de depuración desde la raíz del proyecto:

```bat
gradlew.bat assembleDebug
```

Tras una compilación correcta, el APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Para generar un Android App Bundle de distribución:

```bat
gradlew.bat bundleRelease
```

Configura una firma de versión release de forma segura antes de distribuir el AAB. No subas claves, contraseñas, `local.properties` ni archivos generados al repositorio.

## Importar, conservar y renombrar PDF

1. Selecciona **Abrir un PDF** o **Importar** y elige un documento desde el selector de Android.
2. NOVA PDF guarda el registro del documento y el progreso de lectura en su base local Room.
3. Si el proveedor concede permiso persistente, la aplicación conserva el acceso al URI. Si un archivo compartido solo concede permiso temporal, NOVA PDF lo copia al almacenamiento privado de la aplicación.
4. Para cambiar el nombre que aparece en la biblioteca, abre el menú de tres puntos del documento y selecciona **Renombrar**. Escribe el nombre y guarda. Si no escribes `.pdf`, la aplicación lo agrega.

En esta versión, renombrar cambia únicamente el nombre visible guardado en la biblioteca. No cambia el nombre del archivo original en el proveedor de almacenamiento. **Quitar de la biblioteca** elimina el registro de NOVA PDF, no el PDF de origen. Las copias privadas se eliminan al borrar los datos de la aplicación o desinstalarla.

## Privacidad y permisos

- No requiere registro ni cuenta.
- No declara permisos generales de almacenamiento ni permiso de Internet.
- Los documentos se procesan en el dispositivo y NOVA PDF no los sube a servidores.
- El acceso a archivos se concede mediante el selector de Android o enlaces compartidos recibidos.
- Esta versión no solicita permiso de cámara, porque el escáner todavía no está implementado.
- Se usa almacenamiento privado cuando es necesario conservar un URI temporal.

## Idiomas

El idioma se cambia en **Configuración → Idioma**. La selección se guarda y los idiomas disponibles también se exponen a los ajustes de idioma por aplicación de Android en las versiones compatibles. Algunos diálogos del sistema —como el selector de archivos y el menú para compartir— siguen el idioma del propio Android.

## Pruebas

Se incluyen pruebas unitarias para normalizar nombres de documentos. Ejecuta las pruebas desde la raíz del proyecto después de instalar Gradle y el SDK requeridos:

```bat
gradlew.bat test
```

Las pruebas instrumentadas de Compose requieren un emulador o dispositivo configurado:

```bat
gradlew.bat connectedAndroidTest
```

## Estructura del repositorio

```text
app/src/main/java/com/novapdf/app/
├── core/pdf/              Renderizado y búsqueda de texto PDF
├── data/database/         Entidades Room, base de datos y DAO
├── data/repository/       Repositorios de archivos y preferencias
├── presentation/          ViewModel
└── ui/                    Pantallas Compose, componentes y tema
```

Consulta [ARCHITECTURE.md](ARCHITECTURE.md) y [ROADMAP.md](ROADMAP.md) para más detalles.

## Licencia

Todavía no se ha seleccionado una licencia de código abierto para el proyecto. Las licencias de bibliotecas de terceros están indicadas en la documentación. Añade una licencia de proyecto únicamente después de decidir qué permisos de reutilización y redistribución deseas otorgar.
