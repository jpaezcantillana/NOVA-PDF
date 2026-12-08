# NOVA PDF Architecture

## Main decisions

- **MVVM:** `AppViewModel` exposes observable flows and coordinates UI actions.
- **Room:** document metadata, favorites, bookmarks, and private reading notes.
- **DataStore Preferences:** theme, reduced-motion, and selected application language.
- **AndroidX AppCompat locales:** application-language selection with Android per-app language integration where supported.
- **Storage Access Framework:** PDF and image access through document URIs without broad storage permission.
- **PdfRenderer:** on-demand page rendering. Each page request opens and releases its rendering resources rather than retaining one bitmap for every page.
- **Coroutines:** metadata reads, rendering, search, conversion, and document renaming run off the main thread.

## Local data model

- `DocumentEntity`: Android-granted URI, display title, file metadata, favorite state, last page, and last-opened timestamp.
- `BookmarkEntity`: page index and bookmark label.
- `ReadingNoteEntity`: local note associated with a page; note content is not written into the PDF.

Bookmark and note relations use Room cascade deletion. Removing a library entry does not delete the source document.

## Import and durable access flow

1. Android Storage Access Framework opens the system document picker.
2. The repository reads the provider's display name and file size.
3. The app attempts to retain a persistent read grant. If the provider cannot grant persistent access (as can happen with some incoming share intents), the PDF is copied into the app-private `files/documents` directory and exposed through `FileProvider`.
4. `PdfRenderer` validates the PDF and reads its page count.
5. Room stores the URI, metadata, and reading state.
6. The reader opens the stored URI and saves reading progress.

## Display-name renaming

Renaming updates `DocumentEntity.title` through a Room `UPDATE`. It deliberately does not rename a provider-owned source file: SAF providers do not uniformly support rename operations, and the app may not own the source document. The custom display name survives process death and app restarts. Re-importing the same stored URI refreshes metadata without replacing that custom title.

## Reading flow

`LazyColumn` contains page indices. Composed pages request a bitmap from `PdfRenderEngine`; the engine opens a descriptor, renders one page, then closes the page and renderer. This avoids loading the entire PDF into memory. Each request currently reopens the descriptor; a serialized PDF session and bounded LRU cache are future optimizations.

## Search

Text search uses `PdfRenderer.Page.searchText()` from API 35. Search is sequential on an IO dispatcher and returns page indices with match counts. There is no OCR for scanned/image-only PDFs in this version.

## Localization

String resources are provided for Spanish (default), English, Simplified Chinese, Hindi, Arabic, French, Portuguese, Bengali, Russian, Urdu, and Indonesian. `locale_config.xml` exposes those languages to Android per-app language settings on supported platform versions. The in-app language choice is stored in DataStore.

## Persistence and limitations

Room and DataStore persist data in the app's private sandbox. External URIs remain references to provider-owned content: if a provider deletes a file or revokes access, an operation may fail. Files copied into app-private storage remain available until app data is cleared or the app is uninstalled. Broad storage permission is not requested.
