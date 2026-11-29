# Apple-Apps (iOS und watchOS)

Native iPhone-, iPad- und Apple-Watch-Version von [[README|Rechenmaus]]. Details in [[Technologie]].

**Technik:** Swift 6, SwiftUI, Xcode 27.

| Teil | Ordner | Mindestversion | Bundle-ID |
|---|---|---|---|
| iOS-App (iPhone und iPad) | `Rechenmaus/` | iOS 18 | `de.rechenmaus` |
| watchOS-App (eigenständig, in die iOS-App eingebettet) | `RechenmausWatch/` | watchOS 11 | `de.rechenmaus.watchkitapp` |
| Swift Package mit Aufgabenlogik | `RechenmausKern/` | – | – |

`Rechenmaus.xcodeproj` nutzt synchronisierte Ordner: Neue Dateien in `Rechenmaus/` oder `RechenmausWatch/` übernimmt Xcode automatisch.

## Befehle

```sh
open Rechenmaus.xcodeproj                  # in Xcode öffnen
(cd RechenmausKern && swift test)          # Tests der Aufgabenlogik
xcodebuild -project Rechenmaus.xcodeproj -scheme Rechenmaus \
  -destination 'generic/platform=iOS' CODE_SIGNING_ALLOWED=NO build
```
