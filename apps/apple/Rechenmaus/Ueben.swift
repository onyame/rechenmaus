import RechenmausKern
import SwiftUI

struct Ueben: View {
    let rechenarten: [Rechenart]
    let zahlenraum: Int
    let antwortart: Antwortart
    let zurueck: () -> Void

    private enum Rueckmeldung {
        case keine, richtig, falsch
    }

    @State private var aufgabe: Aufgabe
    @State private var antworten: [Int]
    @State private var rueckmeldung = Rueckmeldung.keine
    @State private var geloest = false
    @State private var kaese = 0
    @State private var fehlversuche = 0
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
        Aufgabenseite {
            Zurueckknopf(beschreibung: "Zurück zur Auswahl", aktion: zurueck)
            Spacer()
            Pille(text: "🧀 \(kaese)", beschreibung: anzahl(kaese, "Käsestück", "Käsestücke"))
                // Käse-Zähler hüpft bei jedem neuen Käsestück
                .keyframeAnimator(initialValue: 1.0, trigger: kaese) { inhalt, groesse in
                    inhalt.scaleEffect(groesse)
                } keyframes: { _ in
                    SpringKeyframe(1.35, duration: 0.12)
                    SpringKeyframe(1.0, spring: .bouncy)
                }
        } aufgabe: {
            Aufgabentext(aufgabe: aufgabe)
        } antworten: { kompakt in
            if antwortart == .eingabe {
                Zahlenfeld(eingabe: $eingabe, zahlenraum: zahlenraum, kompakt: kompakt) { waehle(Int(eingabe) ?? -1) }
            } else {
                HStack(spacing: 14) {
                    ForEach(antworten, id: \.self) { antwort in
                        Antwortknopf(antwort: antwort) { waehle(antwort) }
                    }
                }
            }
        } unten: {
            ZStack {
                switch rueckmeldung {
                case .keine: Color.clear
                case .richtig: rueckmeldungText("Super! 🧀", farbe: Farben.richtig)
                case .falsch: rueckmeldungText("Versuch es noch mal!", farbe: Farben.falsch)
                }
            }
            .frame(minHeight: 40)
            .animation(.spring(duration: 0.25), value: rueckmeldung)
        }
        // kurze Vibration bei richtig und falsch
        .sensoryFeedback(.success, trigger: kaese)
        .sensoryFeedback(.error, trigger: fehlversuche)
        .task(id: geloest) {
            guard geloest else { return }
            try? await Task.sleep(for: .milliseconds(1200))
            guard !Task.isCancelled else { return }
            neueAufgabe()
        }
    }

    private func rueckmeldungText(_ text: String, farbe: Color) -> some View {
        Text(text)
            .font(.system(size: 28, weight: .heavy, design: .rounded))
            .foregroundStyle(farbe)
            .transition(.scale(scale: 0.8).combined(with: .opacity))
    }

    private func waehle(_ antwort: Int) {
        guard !geloest else { return }
        if aufgabe.istRichtig(antwort) {
            rueckmeldung = .richtig
            kaese += 1
            geloest = true
            AccessibilityNotification.Announcement("Super!").post()
        } else {
            rueckmeldung = .falsch
            fehlversuche += 1
            eingabe = ""
            AccessibilityNotification.Announcement("Versuch es noch mal!").post()
        }
    }

    private func neueAufgabe() {
        aufgabe = Aufgabe.erzeugen(aus: rechenarten, bis: zahlenraum)
        antworten = aufgabe.antwortmoeglichkeiten(bis: zahlenraum)
        rueckmeldung = .keine
        eingabe = ""
        geloest = false
    }
}

#Preview {
    Ueben(rechenarten: [.mal, .geteilt], zahlenraum: 100, antwortart: .eingabe) {}
}
