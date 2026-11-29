import Foundation
import RechenmausKern
import Testing

private struct TestTestfaelle: Decodable {
    struct Eingabe: Decodable {
        struct Zeile: Decodable {
            let rechenart: String
            let a: Int
            let b: Int
            let antwort: Int?
            let sekunden: Int?
        }

        let kind_id: String
        let anzeigename: String
        let beginn: String
        let rechenarten: [String]
        let zahlenraum: Int
        let antwortart: String
        let zeit_sekunden: Int
        let dauer_sekunden: Int
        let plattform: String
        let eintraege: [Zeile]
    }

    struct Zusammen: Decodable {
        let beginn: String
        let rechenarten: [String]
        let zahlenraum: Int
        let antwortart: String
        let aufgaben: Int
        let richtig: Int
        let falsch: Int
        let offen: Int
        let zeit_sekunden: Int
        let dauer_sekunden: Int
    }

    struct Fall: Decodable {
        let eingabe: Eingabe
        let dateiname: String
        let markdown: String
        let zusammenfassung: Zusammen
    }

    struct Alt: Decodable {
        let markdown: String
        let zusammenfassung: Zusammen
    }

    let anzahlen: [Int]
    let zeiten_minuten: [Int]
    let antwortarten: [String]
    let faelle: [Fall]
    let alt_v1: Alt
}

private func laden() throws -> TestTestfaelle {
    try testfall("test.json", als: TestTestfaelle.self)
}

private func arten(_ ids: [String]) throws -> [Rechenart] {
    try ids.map { try #require(Rechenart(rawValue: $0)) }
}

private func testergebnis(_ e: TestTestfaelle.Eingabe) throws -> Testergebnis {
    Testergebnis(
        kindId: e.kind_id, anzeigename: e.anzeigename, beginn: e.beginn, rechenarten: try arten(e.rechenarten), zahlenraum: e.zahlenraum,
        antwortart: try #require(Antwortart(rawValue: e.antwortart)),
        zeitSekunden: e.zeit_sekunden, dauerSekunden: e.dauer_sekunden, plattform: e.plattform,
        eintraege: try e.eintraege.map {
            Eintrag(aufgabe: Aufgabe(a: $0.a, b: $0.b, rechenart: try #require(Rechenart(rawValue: $0.rechenart))), antwort: $0.antwort, sekunden: $0.sekunden)
        }
    )
}

private func zusammenfassung(_ z: TestTestfaelle.Zusammen) throws -> Zusammenfassung {
    Zusammenfassung(
        beginn: z.beginn, rechenarten: try arten(z.rechenarten), zahlenraum: z.zahlenraum,
        antwortart: try #require(Antwortart(rawValue: z.antwortart)), aufgaben: z.aufgaben,
        richtig: z.richtig, falsch: z.falsch, offen: z.offen, zeitSekunden: z.zeit_sekunden, dauerSekunden: z.dauer_sekunden
    )
}

@Test func bietetDieselbenAnzahlenUndZeitenAn() throws {
    let t = try laden()
    #expect(Testoptionen.anzahlen == t.anzahlen)
    #expect(Testoptionen.zeitenMinuten == t.zeiten_minuten)
    #expect(Antwortart.allCases.map(\.rawValue) == t.antwortarten)
}

@Test func gemeinsameTestfaelleFuerTests() throws {
    let t = try laden()
    #expect(!t.faelle.isEmpty)
    for fall in t.faelle {
        let test = try testergebnis(fall.eingabe)
        let z = try zusammenfassung(fall.zusammenfassung)
        #expect(test.dateiname == fall.dateiname)
        #expect(test.alsMarkdown == fall.markdown)
        #expect(test.zusammenfassung == z)
        #expect(Zusammenfassung(markdown: fall.markdown) == z)
    }
}

@Test func liestDateienImAltenFormat1() throws {
    let alt = try laden().alt_v1
    #expect(Zusammenfassung(markdown: alt.markdown) == (try zusammenfassung(alt.zusammenfassung)))
}

@Test func erkenntDateienDieKeinTestSind() throws {
    let markdown = try laden().faelle[0].markdown.replacingOccurrences(of: "typ: test", with: "typ: kind")
    #expect(Zusammenfassung(markdown: markdown) == nil)
}

@Test func speichertUndLaedtTests() throws {
    let ordner = FileManager.default.temporaryDirectory.appending(path: UUID().uuidString)
    defer { try? FileManager.default.removeItem(at: ordner) }
    let speicher = Speicher(wurzel: ordner)
    var tests: [Testergebnis] = []
    for fall in try laden().faelle {
        var test = try testergebnis(fall.eingabe)
        test.kindId = "mia"
        try speicher.testSpeichern(test)
        tests.append(test)
    }
    #expect(speicher.testsLaden("mia") == tests.map(\.zusammenfassung).sorted { $0.beginn > $1.beginn })
    #expect(speicher.testsLaden("niemand").isEmpty)
}

@Test func schreibtZeitstempelUndMinuten() throws {
    let datum = try #require(ISO8601DateFormatter().date(from: "2026-11-29T09:15:00Z"))
    #expect(Markdown.zeitstempel(datum, zeitzone: try #require(TimeZone(identifier: "Europe/Berlin"))) == "2026-11-29T10:15:00+01:00")
    #expect(Markdown.zeitstempel(datum, zeitzone: try #require(TimeZone(identifier: "UTC"))) == "2026-11-29T09:15:00+00:00")
    #expect(Markdown.minutenText(245) == "4:05")
    #expect(Markdown.minutenText(60) == "1:00")
}
