import RechenmausKern
import SwiftUI

struct Ueben: View {
    let rechenarten: [Rechenart]
    let zahlenraum: Int
    let antwortart: Antwortart
    let zurueck: () -> Void

    @State private var aufgabe: Aufgabe
    @State private var antworten: [Int]
    @State private var rueckmeldung = ""
    @State private var geloest = false
    @State private var kaese = 0
    @State private var eingabe = ""

    init(rechenarten: [Rechenart], zahlenraum: Int, antwortart: Antwortart, zurueck: @escaping () -> Void) {
        self.rechenarten = rechenarten
        self.zahlenraum = zahlenraum
        self.antwortart = antwortart
        self.zurueck = zurueck
        let aufgabe = Aufgabe.erzeugen(aus: rechenarten, bis: zahlenraum)
        _aufgabe = State(initialValue: aufgabe)
        _antworten = State(initialValue: aufgabe.antwortmoeglichkeiten(bis: zahlenraum))
    }

    var body: some View {
        VStack {
            HStack {
                Zurueckknopf(beschreibung: "Zurück zur Auswahl", aktion: zurueck)
                Spacer()
                Pille(text: "🧀 \(kaese)")
            }
            Spacer()
            VStack(spacing: antwortart == .eingabe ? 14 : 24) {
                Aufgabentext(text: aufgabe.text)
                if antwortart == .eingabe {
                    Zahlenfeld(eingabe: $eingabe, zahlenraum: zahlenraum) { waehle(Int(eingabe) ?? -1) }
                } else {
                    HStack(spacing: 14) {
                        ForEach(antworten, id: \.self) { antwort in
                            Antwortknopf(antwort: antwort) { waehle(antwort) }
                        }
                    }
                }
                Text(rueckmeldung)
                    .font(.system(size: 28, weight: .heavy, design: .rounded))
                    .foregroundStyle(geloest ? Farben.richtig : Farben.falsch)
                    .frame(minHeight: 36)
            }
            Spacer()
        }
        .padding()
        .task(id: geloest) {
            guard geloest else { return }
            try? await Task.sleep(for: .milliseconds(1200))
            guard !Task.isCancelled else { return }
            neueAufgabe()
        }
    }

    private func waehle(_ antwort: Int) {
        guard !geloest else { return }
        if aufgabe.istRichtig(antwort) {
            rueckmeldung = "Super! 🧀"
            kaese += 1
            geloest = true
        } else {
            rueckmeldung = "Versuch es noch mal!"
            eingabe = ""
        }
    }

    private func neueAufgabe() {
        aufgabe = Aufgabe.erzeugen(aus: rechenarten, bis: zahlenraum)
        antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum)
        rueckmeldung = ""
        eingabe = ""
        geloest = false
    }
}

#Preview {
    Ueben(rechenarten: [.mal, .geteilt], zahlenraum: 100, antwortart: .eingabe) {}
}
