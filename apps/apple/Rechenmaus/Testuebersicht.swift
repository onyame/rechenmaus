import RechenmausKern
import SwiftUI

struct Testuebersicht: View {
    let profil: Profil
    let speicher: Speicher
    let zurueck: () -> Void

    @State private var tests: [Zusammenfassung] = []

    var body: some View {
        VStack {
            HStack {
                Button("⬅️", action: zurueck)
                    .font(.system(size: 36))
                    .accessibilityLabel("Zurück zur Auswahl")
                Spacer()
            }
            Text("📊 Meine Tests")
                .font(.system(size: 36, weight: .bold, design: .rounded))
            if tests.isEmpty {
                Spacer()
                Text("Noch keine Tests. 🐭").font(.title2)
                Spacer()
            } else {
                List(tests) { t in
                    HStack {
                        VStack(alignment: .leading) {
                            Text(Zusammenfassung.datumText(t.beginn))
                            Text("\(t.rechenart.name) bis \(t.zahlenraum)")
                                .font(.subheadline)
                                .foregroundStyle(.secondary)
                        }
                        Spacer()
                        Text("\(t.richtig) / \(t.aufgaben)")
                            .font(.title2.weight(.bold))
                        Text("⏱️ \(Markdown.minutenText(t.dauerSekunden))")
                            .monospacedDigit()
                    }
                }
                .listStyle(.plain)
                .frame(maxWidth: 560)
            }
        }
        .padding()
        .onAppear { tests = speicher.testsLaden(profil.id) }
    }
}
