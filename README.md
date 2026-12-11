# NOVA PDF for Android

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** is an offline-first Android PDF reader and document library built with Kotlin and Jetpack Compose. It is designed to let people open, read, organize, bookmark, and keep track of PDF files directly on their devices — without an account or cloud upload.

**Read this README in another language:** [Español](README.es.md) · [简体中文](README.zh-CN.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Français](README.fr.md) · [Português](README.pt.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md) · [Bahasa Indonesia](README.id.md)

## Features in this version

- Import PDFs using Android's Storage Access Framework.
- Open PDFs received from other apps with **Open with** or **Share**.
- Render pages with Android's native `PdfRenderer` and load them on demand.
- Pinch-to-zoom while reading.
- Persistent local library with file name, size, page count, last-opened date, and reading progress.
- Rename a document's **display name inside NOVA PDF** from its document menu. The name is stored in Room and survives app restarts. The original file is not renamed or modified.
- Favorites, filename search, page bookmarks, and private page notes.
- Resume reading from the last page.
- In-document text search on Android 15 (API 35) and later.
- Create a new PDF from one or more images.
- Share a PDF through Android's share sheet.
- Light, dark, and system themes.
- In-app language picker with 11 languages: Spanish, English, Simplified Chinese, Hindi, Arabic, French, Portuguese, Bengali, Russian, Urdu, and Indonesian; system language is also available.
- Offline-first operation. PDFs are not uploaded to a server by this app.

## Project status

This repository contains a working first-stage project structure and implemented features listed above. It is **not yet a complete implementation of every item in the original product specification**. Drawing annotations, PDF text markup, OCR, camera scanning, merge/split/compress, page rearrangement, form editing, signatures, and advanced editing are not implemented in this version. The app does not display those capabilities as working tools.

The debug APK build and unit tests have been verified. The app has not yet been validated on an emulator or physical Android device; complete that check before publishing a release.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- MVVM-style presentation layer
- Navigation Compose
- Room for local document metadata, bookmarks, and notes
- DataStore for theme, motion, and language preferences
- Android Storage Access Framework for file selection
- Android `PdfRenderer` for PDF page rendering
- Android `PdfDocument` for image-to-PDF export
- AndroidX AppCompat for per-app language selection

## Requirements

- Android Studio compatible with the Android Gradle Plugin configured in this repository
- JDK 17 or later
- Android SDK Platform 37.1
- Android 8.0 (API 26) or later
- Internet access for the first Gradle sync and dependency download

## Open and run

1. Clone or download this repository.
2. Open the `NovaPDF` project folder in Android Studio (the folder containing `settings.gradle.kts`).
3. Install Android SDK Platform 37.1 if Android Studio asks for it.
4. Allow Gradle sync to finish.
5. Run the `app` configuration on an emulator or connected Android device.

On Windows, you can build a debug APK from the project root with:

```bat
gradlew.bat assembleDebug
```

The APK output path is `app/build/outputs/apk/debug/app-debug.apk` after a successful build.

To create a release Android App Bundle:

```bat
gradlew.bat bundleRelease
```

Configure release signing securely before distributing an AAB. Never commit signing keys, passwords, `local.properties`, or generated build output.

## Importing, retaining, and renaming PDFs

1. Choose **Open a PDF** or **Import** and select a PDF in Android's file picker.
2. NOVA PDF stores the document entry and reading information in its local Room database.
3. When the selected provider grants persistent access, the app retains that URI permission. When a shared file only has temporary access, NOVA PDF copies it into the app's private document storage.
4. To change the name shown in the library, open the document's three-dot menu and choose **Rename**. Enter the new name and save it. The `.pdf` extension is added when it is omitted.

Renaming in this version changes the library's stored display name only. It does not rename the original file in the user's storage provider. **Remove from library** removes the NOVA PDF database entry, not the source PDF. App-private copies are stored in the app sandbox and are removed when the app's data is cleared or the app is uninstalled.

## Privacy and permissions

- No sign-up or account is required.
- The app does not declare general storage or Internet permission.
- PDFs are processed on the device and are not uploaded by NOVA PDF.
- File access is granted through Android's document picker or incoming share intents.
- Camera permission is not requested in this version because camera scanning is not implemented.
- Private app storage is used when a temporary incoming URI must be retained.

## Localization

The in-app language can be changed under **Settings → Language**. The preference is persisted and the app also exposes supported locales to Android's per-app language settings on supported Android versions. Some Android system dialogs (such as the file picker and share sheet) continue to use the operating system's own language.

## Tests

Unit tests include display-name normalization checks. Run the project tests from the project root after installing the required Android/Gradle toolchain:

```bat
gradlew.bat test
```

Instrumented Compose/UI tests require a configured emulator or physical device:

```bat
gradlew.bat connectedAndroidTest
```

## Repository layout

```text
app/src/main/java/com/novapdf/app/
├── core/pdf/              PDF rendering and text search
├── data/database/         Room entities, database, and DAO
├── data/repository/       File and preference repositories
├── presentation/          ViewModel
└── ui/                    Compose screens, components, and theme
```

See [ARCHITECTURE.md](ARCHITECTURE.md) and [ROADMAP.md](ROADMAP.md) for additional detail.

## License

No project-level open-source license has been selected yet. Third-party library licenses are listed in the project documentation. Add a license only after deciding which reuse and redistribution permissions you want to grant.
