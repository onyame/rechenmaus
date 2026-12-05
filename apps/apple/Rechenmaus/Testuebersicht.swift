import RechenmausKern
import SwiftUI

struct Testuebersicht: View {
    let profil: Profil
    let speicher: Speicher
    let zurueck: () -> Void

    @State private var tests: [Zusammenfassung] = []

    var body: some View {
        VStack(spacing: 12) {
            HStack {
                Zurueckknopf(beschreibung: "Zurück zur Auswahl", aktion: zurueck)
                Spacer()
            }
            Text("📊 Meine Tests")
                .accessibilityLabel("Meine Tests")
                .accessibilityAddTraits(.isHeader)
                .font(.system(size: 34, weight: .heavy, design: .rounded))
                .foregroundStyle(Farben.schullila)
            if tests.isEmpty {
                Spacer()
                Text("Noch keine Tests. 🐭")
                    .font(.title2)
                    .foregroundStyle(Farben.schullila)
                Spacer()
            } else {
                ScrollView {
                    VStack(spacing: 0) {
                        ForEach(Array(tests.enumerated()), id: \.element.id) { i, t in
                            HStack(spacing: 12) {
                                VStack(alignment: .leading) {
                                    Text(Zusammenfassung.datumText(t.beginn))
                                        .foregroundStyle(Farben.text)
                                    Text("\(Rechenart.text(t.rechenarten)) bis \(t.zahlenraum)" + (t.antwortart == .eingabe ? " 🔢" : ""))
                                        .font(.subheadline)
                                        .foregroundStyle(Farben.lavendel)
                                }
                                Spacer()
                                Text("\(t.richtig) / \(t.aufgaben)")
                                    .font(.system(size: 24, weight: .black, design: .rounded))
                                    .foregroundStyle(Farben.schullila)
                                Label(Markdown.minutenText(t.dauerSekunden), systemImage: "timer")
                                    .monospacedDigit()
                                    .foregroundStyle(Farben.text)
                            }
                            .padding(.horizontal, 16)
                            .padding(.vertical, 12)
                            .background(i % 2 == 1 ? Farben.lavendelHell : Farben.karte)
                        }
                    }
                    .background(Farben.karte)
                    .clipShape(.rect(cornerRadius: 28))
                    .shadow(color: Farben.schullila.opacity(0.1), radius: 12, y: 4)
                    .frame(maxWidth: 560)
                    .padding(.vertical, 4)
                }
            }
        }
        .padding()
        .onAppear { tests = speicher.testsLaden(profil.id) }
    }
}
