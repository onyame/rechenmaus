import RechenmausKern
import SwiftUI

struct Testlauf: View {
    let profil: Profil
    let einstellung: Einstellung
    let fertig: (Testergebnis) -> Void
    let abbrechen: () -> Void

    // In @State, damit Uhr und Aufgaben erhalten bleiben, wenn SwiftUI die Ansicht neu erzeugt
    @State private var start = Date.now
    @State private var beginn = Markdown.zeitstempel()
    @State private var aufgaben: [(aufgabe: Aufgabe, antworten: [Int])]
    @State private var eintraege: [Eintrag] = []
    @State private var aufgabeSeit = Date.now
    @State private var beendet = false

    init(profil: Profil, einstellung: Einstellung, fertig: @escaping (Testergebnis) -> Void, abbrechen: @escaping () -> Void) {
        self.profil = profil
        self.einstellung = einstellung
        self.fertig = fertig
        self.abbrechen = abbrechen
        _aufgaben = State(initialValue: (0..<einstellung.anzahl).map { _ in
            let aufgabe = Aufgabe.erzeugen(aus: einstellung.rechenarten, bis: einstellung.zahlenraum)
            return (aufgabe, aufgabe.antwortmoeglichkeiten(bis: einstellung.zahlenraum))
        })
    }

    private var zeitSekunden: Int { einstellung.minuten * 60 }

    var body: some View {
        TimelineView(.periodic(from: start, by: 0.25)) { kontext in
            let rest = max(0, zeitSekunden - Int(kontext.date.timeIntervalSince(start)))
            VStack {
                HStack {
                    Zurueckknopf(beschreibung: "Test abbrechen", aktion: abbrechen)
                    Spacer()
                    Pille(text: "\(min(eintraege.count + 1, einstellung.anzahl)) / \(einstellung.anzahl)")
                    Spacer()
                    Pille(text: "⏱️ \(Markdown.minutenText(rest))", farbe: rest <= 10 ? Farben.falsch : Farben.schullila)
                }
                Spacer()
                if eintraege.count < aufgaben.count {
                    let aktuell = aufgaben[eintraege.count]
                    VStack(spacing: 24) {
                        Aufgabentext(text: aktuell.aufgabe.text)
                        HStack(spacing: 14) {
                            ForEach(aktuell.antworten, id: \.self) { antwort in
                                Antwortknopf(antwort: antwort) { waehle(antwort, fuer: aktuell.aufgabe) }
                            }
                        }
                    }
                }
                Spacer()
            }
            .onChange(of: rest) {
                if rest == 0 { beenden() }
            }
        }
        .padding()
    }

    private func waehle(_ antwort: Int, fuer aufgabe: Aufgabe) {
        guard !beendet else { return }
        let jetzt = Date.now
        eintraege.append(Eintrag(aufgabe: aufgabe, antwort: antwort, sekunden: Int(jetzt.timeIntervalSince(aufgabeSeit).rounded())))
        aufgabeSeit = jetzt
        if eintraege.count == aufgaben.count { beenden() }
    }

    private func beenden() {
        guard !beendet else { return }
        beendet = true
        let dauer = min(zeitSekunden, Int(Date.now.timeIntervalSince(start).rounded()))
        let offen = aufgaben.dropFirst(eintraege.count).map { Eintrag(aufgabe: $0.aufgabe) }
        fertig(Testergebnis(
            kindId: profil.id, anzeigename: profil.anzeigename, beginn: beginn, rechenarten: einstellung.rechenarten,
            zahlenraum: einstellung.zahlenraum, zeitSekunden: zeitSekunden, dauerSekunden: dauer,
            plattform: Testergebnis.plattformIOS, eintraege: eintraege + offen
        ))
    }
}
