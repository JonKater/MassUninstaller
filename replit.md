# Batch Uninstaller - Android App

## Projektübersicht
Native Android-App zur Deinstallation mehrerer Apps mit einem Tap. Entwickelt in Kotlin mit Material Design.

## Projektstatus
- **Entwicklungsstand**: MVP vollständig implementiert
- **Letzte Aktualisierung**: November 2025
- **Build-Status**: Bereit für Android Studio Build

## Architektur
- **Sprache**: Kotlin
- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: 33 (Android 13)
- **Architektur-Pattern**: MVC mit Separation of Concerns

## Hauptkomponenten
1. **MainActivity.kt**: UI-Controller mit Lifecycle-Management
2. **AppAdapter.kt**: RecyclerView-Adapter für App-Liste
3. **AppInfo.kt**: Data Class für App-Metadaten
4. **UninstallHelper.kt**: Queue-basiertes Batch-Processing

## Technologie-Stack
- Kotlin Coroutines für asynchrone Operationen
- Material Design Components
- RecyclerView mit ViewHolder-Pattern
- AndroidX Libraries
- PackageManager API für App-Informationen

## Features
- Multi-Selektion von Apps
- Such- und Filterfunktion
- Sortierung nach Name, Größe, Datum
- Batch-Deinstallation mit Queue-System
- Pull-to-Refresh

## Build-System
- Gradle 7.2.2
- Android Gradle Plugin
- Kotlin Plugin 1.7.10

## Umgebung
- **Entwicklung**: Replit (Projektstruktur erstellt)
- **Build**: Erfordert Android Studio oder Gradle mit Android SDK
- **Testing**: Android Emulator oder physisches Gerät

## Wichtige Notizen
- Das Projekt kann nicht direkt in Replit gebaut werden (keine Android SDK-Unterstützung)
- Alle Dateien sind vollständig und bereit für Import in Android Studio
- Gradle Wrapper muss in Android Studio generiert werden

## Nächste Schritte für Deployment
1. Projekt in Android Studio importieren
2. Gradle Sync durchführen
3. Build ausführen (`./gradlew assembleDebug`)
4. Auf Emulator/Gerät testen
5. Optional: Play Store Deployment vorbereiten
