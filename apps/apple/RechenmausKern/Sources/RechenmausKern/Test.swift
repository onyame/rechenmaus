import Foundation

public enum Testoptionen {
    public static let anzahlen = [5, 10, 20, 30]
    public static let zeitenMinuten = [1, 2, 5, 10]
}

public enum Bewertung: Sendable {
    case richtig, falsch, offen

    public var zeichen: String {
        switch self {
        case .richtig: "✅"
        case .falsch: "❌"
        case .offen: "⏰"
        }
    }
}

public struct Eintrag: Sendable, Equatable {
    public let aufgabe: Aufgabe
    /// `nil`, wenn die Zeit vorher abgelaufen ist
    public let antwort: Int?
    public let sekunden: Int?

    public init(aufgabe: Aufgabe, antwort: Int? = nil, sekunden: Int? = nil) {
        self.aufgabe = aufgabe
        self.antwort = antwort
        self.sekunden = sekunden
    }

    public var bewertung: Bewertung {
        guard let antwort else { return .offen }
        return aufgabe.istRichtig(antwort) ? .richtig : .falsch
    }
}

public struct Zusammenfassung: Sendable, Equatable, Identifiable {
    public let beginn: String
    public let rechenarten: [Rechenart]
    public let zahlenraum: Int
    public let antwortart: Antwortart
    public let aufgaben: Int
    public let richtig: Int
    public let falsch: Int
    public let offen: Int
    public let zeitSekunden: Int
    public let dauerSekunden: Int

    public var id: String { beginn }

    public init(beginn: String, rechenarten: [Rechenart], zahlenraum: Int, antwortart: Antwortart, aufgaben: Int, richtig: Int, falsch: Int, offen: Int, zeitSekunden: Int, dauerSekunden: Int) {
        self.beginn = beginn
        self.rechenarten = Rechenart.sortiert(rechenarten)
        self.zahlenraum = zahlenraum
        self.antwortart = antwortart
        self.aufgaben = aufgaben
        self.richtig = richtig
        self.falsch = falsch
        self.offen = offen
        self.zeitSekunden = zeitSekunden
        self.dauerSekunden = dauerSekunden
    }

    /// Liest die Zusammenfassung aus der Frontmatter. `nil`, wenn die Datei kein Test ist.
    public init?(markdown: String) {
        guard let w = Markdown.frontmatter(markdown), w["typ"] == "test" else { return nil }
        // Format 2: `rechenarten: [plus, minus]`, Format 1: `rechenart: plus`
        let ids = w["rechenarten"].map {
            $0.trimmingCharacters(in: CharacterSet(charactersIn: "[]")).split(separator: ",").map { $0.trimmingCharacters(in: .whitespaces) }
        } ?? [w["rechenart"] ?? ""]
        let arten = ids.compactMap(Rechenart.init(rawValue:))
        guard arten.count == ids.count, !arten.isEmpty,
              let beginn = w["beginn"],
              let zahlenraum = w["zahlenraum"].flatMap(Int.init), Zahlenraum.alle.contains(zahlenraum),
              // ältere Dateien ohne Antwortart: aus drei Antworten ausgewählt
              let antwortart = Antwortart(rawValue: w["antwortart"] ?? "auswahl"),
              let aufgaben = w["aufgaben"].flatMap(Int.init),
              let richtig = w["richtig"].flatMap(Int.init),
              let falsch = w["falsch"].flatMap(Int.init),
              let offen = w["offen"].flatMap(Int.init),
              let zeit = w["zeit_sekunden"].flatMap(Int.init),
              let dauer = w["dauer_sekunden"].flatMap(Int.init)
        else { return nil }
        self.init(beginn: beginn, rechenarten: arten, zahlenraum: zahlenraum, antwortart: antwortart, aufgaben: aufgaben, richtig: richtig, falsch: falsch, offen: offen, zeitSekunden: zeit, dauerSekunden: dauer)
    }

    /// z. B. `29.11.2026 um 10:15`
    public static func datumText(_ beginn: String) -> String {
        let z = Array(beginn)
        func teil(_ von: Int, _ bis: Int) -> String { String(z[von..<bis]) }
        return "\(teil(8, 10)).\(teil(5, 7)).\(teil(0, 4)) um \(teil(11, 16))"
    }
}

public struct Testergebnis: Sendable, Equatable {
    public static let plattformIOS = "ios"

    public var kindId: String
    public var anzeigename: String
    /// Zeitpunkt mit Zeitzone, z. B. `2026-11-29T10:15:30+01:00`
    public var beginn: String
    /// gewählte Rechenarten; jede Aufgabe hat ihre eigene
    public var rechenarten: [Rechenart]
    public var zahlenraum: Int
    public var antwortart: Antwortart
    public var zeitSekunden: Int
    public var dauerSekunden: Int
    public var plattform: String
    public var eintraege: [Eintrag]

    public init(kindId: String, anzeigename: String, beginn: String, rechenarten: [Rechenart], zahlenraum: Int, antwortart: Antwortart, zeitSekunden: Int, dauerSekunden: Int, plattform: String, eintraege: [Eintrag]) {
        self.kindId = kindId
        self.anzeigename = anzeigename
        self.beginn = beginn
        self.rechenarten = rechenarten
        self.zahlenraum = zahlenraum
        self.antwortart = antwortart
        self.zeitSekunden = zeitSekunden
        self.dauerSekunden = dauerSekunden
        self.plattform = plattform
        self.eintraege = eintraege
    }

    public var zusammenfassung: Zusammenfassung {
        func zaehle(_ b: Bewertung) -> Int { eintraege.filter { $0.bewertung == b }.count }
        return Zusammenfassung(
            beginn: beginn, rechenarten: rechenarten, zahlenraum: zahlenraum, antwortart: antwortart, aufgaben: eintraege.count,
            richtig: zaehle(.richtig), falsch: zaehle(.falsch), offen: zaehle(.offen),
            zeitSekunden: zeitSekunden, dauerSekunden: dauerSekunden
        )
    }

    /// z. B. `2026-11-29-101530-ios.md`
    public var dateiname: String {
        let z = Array(beginn)
        func teil(_ von: Int, _ bis: Int) -> String { String(z[von..<bis]) }
        return "\(teil(0, 10))-\(teil(11, 13))\(teil(14, 16))\(teil(17, 19))-\(plattform).md"
    }

    public var alsMarkdown: String {
        let z = zusammenfassung
        let link = "[[Kinder/\(kindId)/Profil|\(anzeigename)]]"
        var zeilen = [
            "---",
            "typ: test",
            "format_version: 2",
            "kind: \(Markdown.yamlText(link))",
            "beginn: \(beginn)",
            "rechenarten: [\(z.rechenarten.map(\.rawValue).joined(separator: ", "))]",
            "zahlenraum: \(zahlenraum)",
            "antwortart: \(antwortart.rawValue)",
            "aufgaben: \(z.aufgaben)",
            "richtig: \(z.richtig)",
            "falsch: \(z.falsch)",
            "offen: \(z.offen)",
            "zeit_sekunden: \(zeitSekunden)",
            "dauer_sekunden: \(dauerSekunden)",
            "plattform: \(plattform)",
            "tags:",
            "  - rechenmaus/test",
            "---",
            "",
            "# 📝 Test am \(Zusammenfassung.datumText(beginn))",
            "",
            "\(link) hat \(z.richtig) von \(z.aufgaben) Aufgaben richtig gelöst.",
            "",
            "- **Aufgaben:** \(Rechenart.text(z.rechenarten)) bis \(zahlenraum)",
            "- **Antworten:** \(antwortart.text)",
            "- **Zeit:** \(Markdown.minutenText(dauerSekunden)) von \(Markdown.minutenText(zeitSekunden)) Minuten",
            "",
            "| Nr. | Aufgabe | Antwort | Bewertung | Zeit (s) |",
            "|---|---|---|---|---|",
        ]
        for (i, e) in eintraege.enumerated() {
            let a = e.aufgabe
            zeilen.append(
                "| \(i + 1) | \(a.a) \(a.rechenart.zeichen) \(a.b) = \(a.ergebnis) | \(e.antwort.map(String.init) ?? "–") | "
                    + "\(e.bewertung.zeichen) | \(e.sekunden.map(String.init) ?? "–") |"
            )
        }
        return zeilen.joined(separator: "\n") + "\n"
    }
}
