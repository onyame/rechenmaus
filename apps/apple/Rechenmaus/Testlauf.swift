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
            let aufgabe = Aufgabe.erzeugen(einstellung.rechenart, bis: einstellung.zahlenraum)
            return (aufgabe, aufgabe.antwortmoeglichkeiten(bis: einstellung.zahlenraum))
        })
    }

    private var zeitSekunden: Int { einstellung.minuten * 60 }

    var body: some View {
        TimelineView(.periodic(from: start, by: 0.25)) { kontext in
            let rest = max(0, zeitSekunden - Int(kontext.date.timeIntervalSince(start)))
            VStack {
                HStack {
                    Button("⬅️", action: abbrechen)
                        .font(.system(size: 36))
                        .accessibilityLabel("Test abbrechen")
                    Spacer()
                    Text("\(min(eintraege.count + 1, einstellung.anzahl)) / \(einstellung.anzahl)")
                        .font(.title2)
                    Spacer()
                    Text("⏱️ \(Markdown.minutenText(rest))")
                        .font(.system(size: 24, weight: rest <= 10 ? .bold : .regular, design: .rounded))
                        .foregroundStyle(rest <= 10 ? .red : .primary)
                        .monospacedDigit()
                }
                Spacer()
                if eintraege.count < aufgaben.count {
                    let aktuell = aufgaben[eintraege.count]
                    VStack(spacing: 24) {
                        Text(aktuell.aufgabe.text)
                            .font(.system(size: 60, weight: .bold, design: .rounded))
                            .minimumScaleFactor(0.5)
                            .lineLimit(1)
                        HStack(spacing: 16) {
                            ForEach(aktuell.antworten, id: \.self) { antwort in
                                Button("\(antwort)") { waehle(antwort, fuer: aktuell.aufgabe) }
                                    .font(.system(size: antwort >= 1000 ? 26 : 32, weight: .semibold, design: .rounded))
                                    .frame(width: 100, height: 88)
                                    .background(.orange, in: .rect(cornerRadius: 20))
                                    .foregroundStyle(.white)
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
            kindId: profil.id, anzeigename: profil.anzeigename, beginn: beginn, rechenart: einstellung.rechenart,
            zahlenraum: einstellung.zahlenraum, zeitSekunden: zeitSekunden, dauerSekunden: dauer,
            plattform: Testergebnis.plattformIOS, eintraege: eintraege + offen
        ))
    }
}
