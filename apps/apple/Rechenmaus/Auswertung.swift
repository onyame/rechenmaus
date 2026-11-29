import RechenmausKern
import SwiftUI

struct Auswertung: View {
    let test: Testergebnis
    let fertig: () -> Void

    var body: some View {
        let z = test.zusammenfassung
        VStack(spacing: 12) {
            Text(z.offen > 0 ? "⏰ Die Zeit ist um!" : "🎉 Geschafft!")
                .font(.system(size: 36, weight: .bold, design: .rounded))
            Text("\(z.richtig) von \(z.aufgaben) richtig")
                .font(.system(size: 40, weight: .heavy, design: .rounded))
            Text(z.richtig > 0 ? String(repeating: "🧀", count: z.richtig) : "🐭")
                .font(.title)
                .multilineTextAlignment(.center)
            Text("✅ \(z.richtig) richtig · ❌ \(z.falsch) falsch · ⏰ \(z.offen) offen")
            Text("\(test.rechenart.name) bis \(test.zahlenraum) · ⏱️ \(Markdown.minutenText(test.dauerSekunden)) von \(Markdown.minutenText(test.zeitSekunden)) Minuten")
                .foregroundStyle(.secondary)

            List(Array(test.eintraege.enumerated()), id: \.offset) { i, e in
                HStack {
                    Text("\(i + 1).").frame(minWidth: 32, alignment: .leading)
                    Text("\(e.aufgabe.a) \(e.aufgabe.rechenart.zeichen) \(e.aufgabe.b) = \(e.aufgabe.ergebnis)")
                    Spacer()
                    Text(e.antwort.map(String.init) ?? "–")
                    Text(e.bewertung.zeichen)
                }
                .font(.title3)
            }
            .listStyle(.plain)
            .frame(maxWidth: 520)

            Button(action: fertig) {
                Text("Fertig ✔️")
                    .font(.title.weight(.semibold))
                    .padding(.horizontal, 24)
                    .padding(.vertical, 12)
                    .background(.teal, in: .rect(cornerRadius: 20))
                    .foregroundStyle(.white)
            }
            .buttonStyle(.plain)
        }
        .padding()
    }
}
