# NOVA PDF Development Roadmap

## Phase 1 — Delivered foundation

- Android Studio / Kotlin / Jetpack Compose project setup.
- Navigation, light/dark/system themes, and reduced-motion preference.
- Room and DataStore persistence.
- SAF import, persistent URI grants, private-copy fallback for temporary share URIs, library, favorites, file metadata, and external PDF intents.
- Native PDF reader, on-demand page rendering, pinch zoom, and reading progress.
- Persistent page bookmarks and private notes.
- In-document text search on API 35+.
- Image-to-PDF conversion.
- Persistent library display-name renaming.
- In-app language selection and localized resources for 11 languages plus system language.
- Localized README files for all supported languages.

## Phase 2 — Advanced reading

- Thumbnail panel and page-index navigation.
- Text extraction/selection/copy where platform APIs allow it.
- PDF outline and internal destination navigation.
- Bounded LRU bitmap cache and serialized PDF session for large documents.
- Single/double page modes, fit-to-page/width, brightness, and night reading mode.

## Phase 3 — Real annotations

- Evaluate native annotation APIs on API 35+ and a compatible implementation for older Android versions.
- Drawing, highlights, notes, and editable geometry.
- Independent persistence and verified export to a modified PDF copy.
- Re-open exported PDFs in tests and confirm annotations.

## Phase 4 — Document tools

- Merge, split, extract, reorder, rotate, and remove pages.
- Compression with quality controls and no guaranteed reduction claim.
- Forms and compatibility handling for encryption, permissions, and digital signatures.
- CameraX scanner, perspective correction, and offline OCR where practical.

## Phase 5 — Quality and release

- Unit, Room, navigation, and UI tests.
- Tests for corrupt, large, protected, and revoked-URI documents.
- Memory and scrolling benchmarks.
- TalkBack, font scaling, and tablet accessibility.
- Privacy policy, license selection, signing, APK/AAB build, and physical-device validation.
