import RechenmausKern
import SwiftUI

/// Farben aus shared/design/farben.json (die Watch hat eigene Dateien, deshalb hier wiederholt).
private enum WatchFarben {
    static let schullila = Color(red: 0x33 / 255, green: 0x25 / 255, blue: 0x65 / 255)
    static let kaese = Color(red: 0xFF / 255, green: 0xC2 / 255, blue: 0x33 / 255)
    static let richtig = Color(red: 0x4C / 255, green: 0xC3 / 255, blue: 0x7E / 255)  // heller für den dunklen Watch-Hintergrund
    static let falsch = Color(red: 0xFF / 255, green: 0x6B / 255, blue: 0x6B / 255)
}

/// Kurze Plus-Aufgaben bis 10. Name, Klasse und Auswahl übernimmt die Watch später vom iPhone.
struct WatchStartseite: View {
    private let zahlenraum = 10
    @State private var aufgabe = Aufgabe.erzeugen(.plus, bis: 10)
    @State private var antworten: [Int] = []
    @State private var kaese = 0
    @State private var fehlversuche = 0
    @State private var falsch = false

    var body: some View {
        VStack(spacing: 6) {
            HStack {
                Spacer()
                Text("🧀 \(kaese)")
                    .font(.system(.footnote, design: .rounded, weight: .heavy))
                    .padding(.horizontal, 8)
                    .padding(.vertical, 2)
                    .background(WatchFarben.schullila, in: .capsule)
                    .accessibilityLabel("\(kaese) \(kaese == 1 ? "Käsestück" : "Käsestücke")")
            }
            Text(aufgabe.text)
                .font(.system(.title2, design: .rounded, weight: .black))
                .minimumScaleFactor(0.6)
                .lineLimit(1)
                .foregroundStyle(falsch ? WatchFarben.falsch : .white)
                .accessibilityLabel("\(aufgabe.a) plus \(aufgabe.b) gleich?")
            HStack(spacing: 6) {
                ForEach(antworten, id: \.self) { antwort in
                    Button {
                        waehle(antwort)
                    } label: {
                        Text("\(antwort)")
                            .font(.system(.title3, design: .rounded, weight: .heavy))
                            .foregroundStyle(WatchFarben.schullila)
                            .frame(maxWidth: .infinity, minHeight: 44)
                    }
                    .buttonStyle(.plain)
                    .background(WatchFarben.kaese, in: .rect(cornerRadius: 14))
                }
            }
        }
        .padding(.horizontal, 4)
        // Vibration am Handgelenk bei richtig und falsch
        .sensoryFeedback(.success, trigger: kaese)
        .sensoryFeedback(.error, trigger: fehlversuche)
        .onAppear {
            if antworten.isEmpty { antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum) }
        }
    }

    private func waehle(_ antwort: Int) {
        if aufgabe.istRichtig(antwort) {
            kaese += 1
            falsch = false
            aufgabe = Aufgabe.erzeugen(.plus, bis: zahlenraum)
            antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum)
        } else {
            fehlversuche += 1
            falsch = true
        }
    }
}

#Preview {
    WatchStartseite()
}
