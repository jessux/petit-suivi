# Petit Suivi

Suivi bébé (tétées, biberons, changes, dodo, soins) pour Android, simple et hors ligne.
Interface : `assets/index.html` (WebView, données en localStorage). Widget d'écran d'accueil inclus.

## Build

Android SDK (build-tools 35, platform 35) + JDK, sans Gradle :

    powershell -ExecutionPolicy Bypass -File build.ps1

Produit `Petit-Suivi.apk` (signé avec la clé debug). L'APK est aussi publié dans les Releases.
