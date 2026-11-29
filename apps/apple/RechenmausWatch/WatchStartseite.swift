import RechenmausKern
import SwiftUI

struct WatchStartseite: View {
    private let aufgabe = Aufgabe(a: 3, b: 4, rechenart: .plus)
    private let antworten = [6, 7, 8]
    @State private var rueckmeldung = ""

    var body: some View {
        VStack(spacing: 8) {
            Text(aufgabe.text)
                .font(.system(.title2, design: .rounded, weight: .bold))
            HStack(spacing: 6) {
                ForEach(antworten, id: \.self) { antwort in
                    Button("\(antwort)") {
                        rueckmeldung = aufgabe.istRichtig(antwort) ? "Super! 🧀" : "Noch mal!"
                    }
                    .tint(.orange)
                }
            }
            Text(rueckmeldung)
                .font(.footnote)
        }
    }
}

#Preview {
    WatchStartseite()
}
