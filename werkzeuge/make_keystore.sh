#!/bin/bash
# Legt den Signaturschlüssel der Android-App Rechenmaus an und trägt ihn in apps/android/keystore.properties ein.
# Einmalig ausführen; das Passwort wird verdeckt abgefragt. Ein vorhandener Schlüssel wird nie überschrieben.
#
# Aufruf: werkzeuge/make_keystore.sh [Schlüsseldatei]
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
store="${1:-$HOME/.android-keys/rechenmaus-release.jks}"
[[ "$store" == /* ]] || store="$PWD/$store"
props="${KEYSTORE_PROPERTIES:-$root/apps/android/keystore.properties}"
alias_name="rechenmaus"
keytool="${JAVA_HOME:-/Applications/Android Studio.app/Contents/jbr/Contents/Home}/bin/keytool"

for file in "$store" "$props"; do
  if [[ -e "$file" ]]; then
    echo "Abbruch: $file gibt es schon." >&2
    exit 1
  fi
done

read -rsp "Neues Passwort (mindestens 12 Zeichen): " password; echo
read -rsp "Passwort wiederholen: " repeated; echo
if [[ "$password" != "$repeated" ]]; then echo "Abbruch: Die Passwörter sind verschieden." >&2; exit 1; fi
if [[ ${#password} -lt 12 ]]; then echo "Abbruch: Das Passwort ist zu kurz." >&2; exit 1; fi
# Properties-Dateien deuten Backslash und Umlaute um, Leerzeichen am Rand gehen verloren
if LC_ALL=C grep -q '[^!-~]\|\\' <<<"$password"; then
  echo "Abbruch: Bitte nur Buchstaben ohne Umlaute, Ziffern und Zeichen ohne Leerzeichen und Backslash." >&2
  exit 1
fi

umask 077
mkdir -p "$(dirname "$store")"
# Passwort über die Umgebung, damit es nicht in der Prozessliste steht. 100 Jahre gültig.
KEYSTORE_PASSWORD="$password" "$keytool" -genkeypair -storetype PKCS12 -keystore "$store" -alias "$alias_name" \
  -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Andreas Schreiber" \
  -storepass:env KEYSTORE_PASSWORD

{
  echo "storeFile=$store"
  echo "storePassword=$password"
  echo "keyAlias=$alias_name"
  echo "keyPassword=$password"
} >"$props"

echo
echo "Schlüssel:     $store"
echo "Zugangsdaten:  $props"
echo "Jetzt beides sichern (z. B. Passwortmanager): Ohne den Schlüssel sind keine Updates mehr möglich."
