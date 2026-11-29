import RechenmausKern
import SwiftUI

/// Kurze Plus-Aufgaben bis 10. Name, Klasse und Auswahl übernimmt die Watch später vom iPhone.
struct WatchStartseite: View {
    private let zahlenraum = 10
    @State private var aufgabe = Aufgabe.erzeugen(.plus, bis: 10)
    @State private var antworten: [Int] = []
    @State private var rueckmeldung = ""

    var body: some View {
        VStack(spacing: 8) {
            Text(aufgabe.text)
                .font(.system(.title2, design: .rounded, weight: .bold))
            HStack(spacing: 6) {
                ForEach(antworten, id: \.self) { antwort in
                    Button("\(antwort)") {
                        if aufgabe.istRichtig(antwort) {
                            rueckmeldung = "Super! 🧀"
                            aufgabe = Aufgabe.erzeugen(.plus, bis: zahlenraum)
                            antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum)
                        } else {
                            rueckmeldung = "Noch mal!"
                        }
                    }
                    .tint(.orange)
                }
            }
            Text(rueckmeldung)
                .font(.footnote)
        }
        .onAppear {
            if antworten.isEmpty { antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum) }
        }
    }
}

#Preview {
    WatchStartseite()
}
