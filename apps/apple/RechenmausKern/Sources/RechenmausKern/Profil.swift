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

    public var jahrgangsname: String {
        Profil.jahrgangsname(jahrgangsstufe)
    }

    /// Bezeichnungen der Jahrgänge wie an der KGS Mainzer Straße.
    public static func jahrgangsname(_ stufe: Int) -> String {
        switch stufe {
        case 1: "Ersti"
        case 2: "Zweiti"
        case 3: "Dritti"
        case 4: "Vierti"
        default: preconditionFailure("Jahrgangsstufe \(stufe) gibt es nicht")
        }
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
        let zeilen = [
            "---",
            "typ: kind",
            "format_version: 1",
            "id: \(id)",
            "anzeigename: \(Markdown.yamlText(anzeigename))",
            "jahrgangsstufe: \(jahrgangsstufe)",
            "jahrgangsname: \(Markdown.yamlText(jahrgangsname))",
            "erstellt: \(erstellt)",
            "tags:",
            "  - rechenmaus/kind",
            "---",
            "",
            "# 🐭 \(anzeigename)",
            "",
            "\(anzeigename) gehört zu den \(jahrgangsname)s (\(jahrgangsstufe). Klasse).",
        ]
        return zeilen.joined(separator: "\n") + "\n"
    }

    /// Liest ein Profil aus der Frontmatter. Gibt `nil` zurück, wenn Angaben fehlen.
    public init?(markdown: String) {
        guard let werte = Markdown.frontmatter(markdown) else { return nil }
        guard werte["typ"] == "kind",
              let id = werte["id"],
              let anzeigename = werte["anzeigename"],
              let erstellt = werte["erstellt"],
              let stufe = werte["jahrgangsstufe"].flatMap(Int.init),
              Profil.jahrgangsstufen.contains(stufe)
        else { return nil }
        self.init(id: id, anzeigename: anzeigename, jahrgangsstufe: stufe, erstellt: erstellt)
    }
}
