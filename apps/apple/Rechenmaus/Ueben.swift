import RechenmausKern
import SwiftUI

struct Ueben: View {
    let rechenart: Rechenart
    let zahlenraum: Int
    let zurueck: () -> Void

    @State private var aufgabe: Aufgabe
    @State private var antworten: [Int]
    @State private var rueckmeldung = ""
    @State private var geloest = false
    @State private var kaese = 0

    init(rechenart: Rechenart, zahlenraum: Int, zurueck: @escaping () -> Void) {
        self.rechenart = rechenart
        self.zahlenraum = zahlenraum
        self.zurueck = zurueck
        let aufgabe = Aufgabe.erzeugen(rechenart, bis: zahlenraum)
        _aufgabe = State(initialValue: aufgabe)
        _antworten = State(initialValue: aufgabe.antwortmoeglichkeiten(bis: zahlenraum))
    }

    var body: some View {
        VStack {
            HStack {
                Button("⬅️", action: zurueck)
                    .font(.system(size: 36))
                    .accessibilityLabel("Zurück zur Auswahl")
                Spacer()
                Text("🧀 \(kaese)")
                    .font(.system(size: 28, weight: .semibold, design: .rounded))
            }
            Spacer()
            VStack(spacing: 24) {
                Text(aufgabe.text)
                    .font(.system(size: 60, weight: .bold, design: .rounded))
                    .minimumScaleFactor(0.5)
                    .lineLimit(1)
                HStack(spacing: 16) {
                    ForEach(antworten, id: \.self) { antwort in
                        Button("\(antwort)") { waehle(antwort) }
                            .font(.system(size: antwort >= 1000 ? 26 : 32, weight: .semibold, design: .rounded))
                            .frame(width: 100, height: 88)
                            .background(.orange, in: .rect(cornerRadius: 20))
                            .foregroundStyle(.white)
                    }
                }
                Text(rueckmeldung)
                    .font(.title2)
                    .frame(minHeight: 32)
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
        }
    }

    private func neueAufgabe() {
        aufgabe = Aufgabe.erzeugen(rechenart, bis: zahlenraum)
        antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum)
        rueckmeldung = ""
        geloest = false
    }
}

#Preview {
    Ueben(rechenart: .mal, zahlenraum: 100) {}
}
