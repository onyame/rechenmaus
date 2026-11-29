import RechenmausKern
import Testing

private struct AufgabenTestfaelle: Decodable {
    struct Art: Decodable {
        let id: String
        let zeichen: String
        let name: String
        let fachbegriff: String
    }

    struct Ergebnis: Decodable {
        let rechenart: String
        let a: Int
        let b: Int
        let ergebnis: Int
        let text: String
    }

    struct Gueltigkeit: Decodable {
        let rechenart: String
        let zahlenraum: Int
        let a: Int
        let b: Int
        let gueltig: Bool
    }

    let rechenarten: [Art]
    let zahlenraeume: [Int]
    let ergebnisse: [Ergebnis]
    let gueltigkeit: [Gueltigkeit]
}

private func laden() throws -> AufgabenTestfaelle {
    try testfall("aufgaben.json", als: AufgabenTestfaelle.self)
}

@Test func bietetDieselbenRechenartenUndZahlenraeumeAn() throws {
    let t = try laden()
    #expect(Rechenart.allCases.map(\.rawValue) == t.rechenarten.map(\.id))
    for art in t.rechenarten {
        let r = try #require(Rechenart(rawValue: art.id))
        #expect([r.zeichen, r.name, r.fachbegriff] == [art.zeichen, art.name, art.fachbegriff])
    }
    #expect(Zahlenraum.alle == t.zahlenraeume)
}

@Test func rechnetRichtig() throws {
    for fall in try laden().ergebnisse {
        let aufgabe = Aufgabe(a: fall.a, b: fall.b, rechenart: try #require(Rechenart(rawValue: fall.rechenart)))
        #expect(aufgabe.ergebnis == fall.ergebnis)
        #expect(aufgabe.text == fall.text)
        #expect(aufgabe.istRichtig(fall.ergebnis))
        #expect(!aufgabe.istRichtig(fall.ergebnis + 1))
    }
}

@Test func erkenntGueltigeAufgaben() throws {
    for fall in try laden().gueltigkeit {
        let aufgabe = Aufgabe(a: fall.a, b: fall.b, rechenart: try #require(Rechenart(rawValue: fall.rechenart)))
        #expect(aufgabe.istGueltig(bis: fall.zahlenraum) == fall.gueltig, "\(fall)")
    }
}

@Test func eingabeAufDemZahlenfeld() {
    #expect(Zahlenraum.maxStellen(10) == 2)
    #expect(Zahlenraum.maxStellen(1000) == 4)
    #expect(Zahlenraum.zifferAnhaengen("1", 2, bis: 20) == "12")
    #expect(Zahlenraum.zifferAnhaengen("12", 3, bis: 20) == "12")
    #expect(Zahlenraum.zifferAnhaengen("999", 9, bis: 1000) == "9999")
    #expect(Zahlenraum.zifferAnhaengen("", 0, bis: 10) == "0")
    #expect(Zahlenraum.zifferAnhaengen("0", 7, bis: 10) == "7")
    #expect(Zahlenraum.zifferAnhaengen("0", 0, bis: 10) == "0")
}

@Test func mischtNurDieGewaehltenRechenarten() {
    #expect(Rechenart.sortiert([.geteilt, .plus, .geteilt]) == [.plus, .geteilt])
    #expect(Rechenart.text([.plus]) == "Plus")
    #expect(Rechenart.text([.minus, .plus]) == "Plus und Minus")
    #expect(Rechenart.text([.geteilt, .plus, .mal]) == "Plus, Mal und Geteilt")

    let gewaehlt: [Rechenart] = [.minus, .mal]
    let aufgaben = (0..<500).map { _ in Aufgabe.erzeugen(aus: gewaehlt, bis: 100) }
    #expect(aufgaben.allSatisfy { gewaehlt.contains($0.rechenart) && $0.istGueltig(bis: 100) })
    #expect(Set(aufgaben.map(\.rechenart)) == Set(gewaehlt))
}

@Test(arguments: Rechenart.allCases, Zahlenraum.alle)
func zufaelligeAufgabenSindGueltig(rechenart: Rechenart, n: Int) {
    for _ in 0..<500 {
        let aufgabe = Aufgabe.erzeugen(rechenart, bis: n)
        #expect(aufgabe.istGueltig(bis: n), "\(aufgabe)")

        let antworten = aufgabe.antwortmoeglichkeiten(bis: n)
        #expect(antworten.count == 3)
        #expect(Set(antworten).count == 3)
        #expect(antworten.contains(aufgabe.ergebnis))
        #expect(antworten.allSatisfy { (0...n).contains($0) })
    }
}
