import Foundation

public struct Profil: Sendable, Equatable {
    public static let jahrgangsstufen = 1...4
    public static let maxNamenslaenge = 20

    public let id: String
    public let anzeigename: String
    public let jahrgangsstufe: Int
    /// Datum im Format JJJJ-MM-TT
    public let erstellt: String

    public init(id: String, anzeigename: String, jahrgangsstufe: Int, erstellt: String) {
        self.id = id
        self.anzeigename = anzeigename
        self.jahrgangsstufe = jahrgangsstufe
        self.erstellt = erstellt
    }

    public init(eingabe: String, jahrgangsstufe: Int, erstellt: String) {
        let anzeigename = Profil.bereinigeName(eingabe)
        self.init(id: Profil.idAusName(anzeigename), anzeigename: anzeigename, jahrgangsstufe: jahrgangsstufe, erstellt: erstellt)
    }

    public var klassenname: String? {
        Profil.klassenname(jahrgangsstufe)
    }

    public static func klassenname(_ stufe: Int) -> String? {
        stufe == 1 ? "Mäuseklasse" : nil
    }

    /// Entfernt Leerzeichen am Rand und fasst mehrere Leerzeichen zusammen.
    public static func bereinigeName(_ eingabe: String) -> String {
        eingabe.split(whereSeparator: \.isWhitespace).joined(separator: " ")
    }

    /// Erzeugt eine ASCII-ID für Ordnernamen, z. B. „Özlem“ → „oezlem“.
    public static func idAusName(_ name: String) -> String {
        let umschrieben = name.lowercased()
            .replacingOccurrences(of: "ä", with: "ae")
            .replacingOccurrences(of: "ö", with: "oe")
            .replacingOccurrences(of: "ü", with: "ue")
            .replacingOccurrences(of: "ß", with: "ss")
        let marken: Set<Unicode.GeneralCategory> = [.nonspacingMark, .spacingMark, .enclosingMark]

        var id = ""
        var trenner = false
        for zeichen in umschrieben.decomposedStringWithCanonicalMapping.unicodeScalars {
            if marken.contains(zeichen.properties.generalCategory) { continue }
            if ("a"..."z").contains(zeichen) || ("0"..."9").contains(zeichen) {
                if trenner && !id.isEmpty { id += "-" }
                id.unicodeScalars.append(zeichen)
                trenner = false
            } else {
                trenner = true
            }
        }
        return id.isEmpty ? "kind" : id
    }

    public var alsMarkdown: String {
        var zeilen = [
            "---",
            "typ: kind",
            "format_version: 1",
            "id: \(id)",
            "anzeigename: \(Profil.yamlText(anzeigename))",
            "jahrgangsstufe: \(jahrgangsstufe)",
        ]
        if let klassenname { zeilen.append("klassenname: \(Profil.yamlText(klassenname))") }
        zeilen += [
            "erstellt: \(erstellt)",
            "tags:",
            "  - rechenmaus/kind",
            "---",
            "",
            "# 🐭 \(anzeigename)",
            "",
            klassenname.map { "\(anzeigename) ist in der \($0) (\(jahrgangsstufe). Klasse)." }
                ?? "\(anzeigename) ist in der \(jahrgangsstufe). Klasse.",
        ]
        return zeilen.joined(separator: "\n") + "\n"
    }

    /// Liest ein Profil aus der Frontmatter. Gibt `nil` zurück, wenn Angaben fehlen.
    public init?(markdown: String) {
        let teile = markdown.split(separator: "\n", omittingEmptySubsequences: false).map(String.init)
        guard teile.first == "---", let ende = teile.dropFirst().firstIndex(of: "---") else { return nil }

        var werte: [String: String] = [:]
        for zeile in teile[1..<ende] {
            guard let trenner = zeile.range(of: ": ") else { continue }
            let schluessel = String(zeile[..<trenner.lowerBound])
            guard !schluessel.isEmpty, schluessel.allSatisfy({ $0.isLowercase || $0 == "_" }) else { continue }
            werte[schluessel] = Profil.yamlTextLesen(String(zeile[trenner.upperBound...]))
        }

        guard werte["typ"] == "kind",
              let id = werte["id"],
              let anzeigename = werte["anzeigename"],
              let erstellt = werte["erstellt"],
              let stufe = werte["jahrgangsstufe"].flatMap(Int.init),
              Profil.jahrgangsstufen.contains(stufe)
        else { return nil }
        self.init(id: id, anzeigename: anzeigename, jahrgangsstufe: stufe, erstellt: erstellt)
    }

    private static func yamlText(_ wert: String) -> String {
        "\"" + wert.replacingOccurrences(of: "\\", with: "\\\\").replacingOccurrences(of: "\"", with: "\\\"") + "\""
    }

    private static func yamlTextLesen(_ wert: String) -> String {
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
}
