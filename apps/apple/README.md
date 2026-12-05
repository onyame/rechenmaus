# Apple-Apps (iOS und watchOS)

Native iPhone-, iPad- und Apple-Watch-Version von [[README|Rechenmaus]]. Details in [[Technologie]].

**Technik:** Swift 6, SwiftUI, Xcode 27.

| Teil | Ordner | Mindestversion | Bundle-ID |
|---|---|---|---|
| iOS-App (iPhone und iPad) | `Rechenmaus/` | iOS 18 | `de.rechenmaus` |
| watchOS-App (eigenständig, in die iOS-App eingebettet) | `RechenmausWatch/` | watchOS 11 | `de.rechenmaus.watchkitapp` |
| Swift Package mit Aufgabenlogik | `RechenmausKern/` | – | – |
| UI-Test „Rundgang“ (geht einmal durch die App, speichert Screenshots) | `RechenmausUITests/` | iOS 18 | `de.rechenmaus.uitests` |

`Rechenmaus.xcodeproj` nutzt synchronisierte Ordner: Neue Dateien in `Rechenmaus/` oder `RechenmausWatch/` übernimmt Xcode automatisch.

App-Symbole und Startbild erzeugt `werkzeuge/apple_symbole.py`. Das gemeinsame Schema liegt in `Rechenmaus.xcodeproj/xcshareddata/xcschemes/`.

## Befehle

```sh
open Rechenmaus.xcodeproj                  # in Xcode öffnen
(cd RechenmausKern && swift test)          # Tests der Aufgabenlogik
xcodebuild -project Rechenmaus.xcodeproj -scheme Rechenmaus \
  -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build
```

### Im Simulator prüfen

```sh
SIM=<Simulator-ID aus `xcrun simctl list devices`>
xcrun simctl uninstall $SIM de.rechenmaus      # frischer Start ohne Profil
TEST_RUNNER_FOTOS=/tmp/fotos xcodebuild -project Rechenmaus.xcodeproj -scheme Rechenmaus \
  -destination "platform=iOS Simulator,id=$SIM" test
```
