# Android-App

Native Android-Version von [[README|Rechenmaus]] für Smartphones und Tablets. Details in [[Technologie]].

**Technik:** Kotlin 2.4, Jetpack Compose (BOM 2026.11.01), Material 3, Android Gradle Plugin 9.5, Gradle 9.9 (Kotlin DSL, Version Catalog in `gradle/libs.versions.toml`).

- Mindestversion: Android 8 (API 26), Ziel: API 37
- App-ID: `de.rechenmaus`

## Befehle

```sh
./gradlew assembleDebug        # Debug-APK bauen
./gradlew testDebugUnitTest    # Unit-Tests
```

Oder den Ordner in Android Studio öffnen. Aufgabenlogik: `app/src/main/java/de/rechenmaus/kern/Aufgaben.kt`.
