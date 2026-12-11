# NOVA PDF pour Android

<div align="center">
  <img src="assets/cover.png" width="100%" alt="Portada del proyecto">
</div>

**NOVA PDF** est un lecteur PDF et une bibliothèque de documents Android développés avec Kotlin et Jetpack Compose. L’application privilégie le mode hors ligne : les PDF sont ouverts, lus et organisés directement sur l’appareil, sans compte ni envoi vers le cloud.

**Autres langues :** [English](README.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [हिन्दी](README.hi.md) · [العربية](README.ar.md) · [Português](README.pt.md) · [বাংলা](README.bn.md) · [Русский](README.ru.md) · [اردو](README.ur.md) · [Bahasa Indonesia](README.id.md)

## Fonctionnalités de cette version

- Import de PDF via le sélecteur de fichiers Android et ouverture des PDF reçus depuis d’autres applications.
- Rendu des pages avec le `PdfRenderer` natif et chargement à la demande, avec zoom par pincement.
- Bibliothèque locale persistante : nom, taille, nombre de pages, date de dernière ouverture et progression de lecture.
- Modification du **nom affiché dans NOVA PDF** depuis le menu du document. Le nom est stocké dans Room et conservé après redémarrage ; le fichier original n’est pas renommé ni modifié.
- Favoris, recherche par nom, marque-pages, notes privées et reprise à la dernière page.
- Recherche de texte dans le PDF sous Android 15 (API 35) ou ultérieur.
- Création d’un PDF à partir d’une ou plusieurs images et partage via Android.
- Thèmes clair, sombre et système.
- 11 langues : espagnol, anglais, chinois simplifié, hindi, arabe, français, portugais, bengali, russe, ourdou et indonésien, ainsi que la langue du système.
- Les documents ne sont pas téléversés vers un serveur par l’application.

## État du projet

Ce dépôt contient une première étape fonctionnelle. **Toutes les fonctions de la spécification initiale ne sont pas encore implémentées.** Le dessin et le surlignage dans les pages, l’intégration des annotations dans le PDF, l’OCR, le scan par caméra, la fusion, la division, la compression, le réordonnancement des pages, les formulaires et les signatures ne sont pas disponibles dans cette version.

La compilation et les tests sur un appareil Android réel n’ont pas été effectués dans l’environnement actuel. Une validation est nécessaire avant publication.

## Technologies et prérequis

Kotlin, Jetpack Compose, Material 3, MVVM, Navigation Compose, Room, DataStore, Android Storage Access Framework, `PdfRenderer`, `PdfDocument` et AndroidX AppCompat. Prérequis : Android Studio, JDK 17, Android SDK Platform 37 et Android 8.0 (API 26) ou version ultérieure. Internet est nécessaire lors de la première synchronisation Gradle.

## Ouvrir et exécuter

Ouvrez dans Android Studio le dossier `NovaPDF` contenant `settings.gradle.kts`, installez Android SDK Platform 37 si nécessaire, attendez la synchronisation Gradle puis lancez `app`. Sous Windows, générez un APK debug avec :

```bat
gradlew.bat assembleDebug
```

Pour générer un AAB, lancez `gradlew.bat bundleRelease` et configurez une signature release sécurisée avant distribution.

## Importer, conserver et renommer des PDF

Choisissez **Open a PDF** ou **Import** dans le sélecteur Android. L’application conserve l’autorisation URI persistante lorsque le fournisseur la propose ; pour les PDF partagés avec une autorisation temporaire, elle copie le fichier dans son stockage privé. Pour changer le nom affiché dans la bibliothèque, ouvrez le menu à trois points puis choisissez **Rename**. Le nom est conservé dans NOVA PDF, mais le fichier source n’est pas renommé. **Remove from library** supprime uniquement l’entrée de la bibliothèque. Les copies privées disparaissent lorsque les données de l’application sont effacées ou lorsque l’application est désinstallée.

## Confidentialité et tests

Aucun compte, permission générale de stockage ou permission Internet n’est requis. Les PDF sont traités sur l’appareil. Des tests unitaires de normalisation des noms sont inclus (`gradlew.bat test`). Les tests Compose instrumentés nécessitent un émulateur ou appareil (`gradlew.bat connectedAndroidTest`).

Voir [ARCHITECTURE.md](ARCHITECTURE.md) et [ROADMAP.md](ROADMAP.md). Aucune licence open source n’a encore été choisie pour le projet.
