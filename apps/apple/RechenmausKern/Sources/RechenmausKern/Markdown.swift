import Foundation

public enum Markdown {
    /// Text für YAML in Anführungszeichen, z. B. `Jo "Jojo"` → `"Jo \"Jojo\""`.
    public static func yamlText(_ wert: String) -> String {
        "\"" + wert.replacingOccurrences(of: "\\", with: "\\\\").replacingOccurrences(of: "\"", with: "\\\"") + "\""
    }

    static func yamlTextLesen(_ wert: String) -> String {
        guard wert.hasPrefix("\""), wert.hasSuffix("\""), wert.count >= 2 else { return wert }
        var ergebnis = ""
        var maskiert = false
        for zeichen in wert.dropFirst().dropLast() {
            if maskiert {
                ergebnis.append(zeichen)
                maskiert = false
            } else if zeichen == "\\" {
                maskiert = true
            } else {
                ergebnis.append(zeichen)
            }
        }
        return ergebnis
    }

    /// Liest die einfachen `schluessel: wert`-Zeilen der Frontmatter.
    public static func frontmatter(_ markdown: String) -> [String: String]? {
        let teile = markdown.split(separator: "\n", omittingEmptySubsequences: false).map(String.init)
        guard teile.first == "---", let ende = teile.dropFirst().firstIndex(of: "---") else { return nil }

        var werte: [String: String] = [:]
        for zeile in teile[1..<ende] {
            guard let trenner = zeile.range(of: ": ") else { continue }
            let schluessel = String(zeile[..<trenner.lowerBound])
            guard !schluessel.isEmpty, schluessel.allSatisfy({ ("a"..."z").contains($0) || $0 == "_" }) else { continue }
            werte[schluessel] = yamlTextLesen(String(zeile[trenner.upperBound...]))
        }
        return werte
    }

    /// Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00`.
    public static func zeitstempel(_ datum: Date = .now, zeitzone: TimeZone = .current) -> String {
        var kalender = Calendar(identifier: .gregorian)
        kalender.timeZone = zeitzone
        let t = kalender.dateComponents([.year, .month, .day, .hour, .minute, .second], from: datum)
        let versatz = zeitzone.secondsFromGMT(for: datum) / 60
        func zwei(_ z: Int) -> String { z < 10 ? "0\(z)" : "\(z)" }
        return "\(t.year!)-\(zwei(t.month!))-\(zwei(t.day!))T\(zwei(t.hour!)):\(zwei(t.minute!)):\(zwei(t.second!))"
            + (versatz >= 0 ? "+" : "-") + "\(zwei(abs(versatz) / 60)):\(zwei(abs(versatz) % 60))"
    }

    /// Sekunden als Minuten, z. B. 245 → `4:05`.
    public static func minutenText(_ sekunden: Int) -> String {
        "\(sekunden / 60):" + (sekunden % 60 < 10 ? "0" : "") + "\(sekunden % 60)"
    }
}
