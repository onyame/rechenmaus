import RechenmausKern
import SwiftUI

struct Auswertung: View {
    let test: Testergebnis
    let fertig: () -> Void

    var body: some View {
        let z = test.zusammenfassung
        VStack(spacing: 10) {
            Text(z.offen > 0 ? "⏰ Die Zeit ist um!" : "🎉 Geschafft!")
                .font(.system(size: 30, weight: .heavy, design: .rounded))
                .foregroundStyle(Farben.schullila)
            Text("\(z.richtig) von \(z.aufgaben) richtig")
                .font(.system(size: 42, weight: .black, design: .rounded))
                .foregroundStyle(Farben.schullila)
            Text(z.richtig > 0 ? String(repeating: "🧀", count: z.richtig) : "🐭")
                .font(.title)
                .multilineTextAlignment(.center)
            HStack(spacing: 12) {
                Text("✅ \(z.richtig) richtig").foregroundStyle(Farben.richtig)
                Text("❌ \(z.falsch) falsch").foregroundStyle(Farben.falsch)
                Text("⏰ \(z.offen) offen").foregroundStyle(Farben.offen)
            }
            .font(.system(size: 17, weight: .bold, design: .rounded))
            Text("\(Rechenart.text(test.rechenarten)) bis \(test.zahlenraum) · \(test.antwortart.text) · ⏱️ \(Markdown.minutenText(test.dauerSekunden)) von \(Markdown.minutenText(test.zeitSekunden)) Minuten")
                .font(.subheadline)
                .foregroundStyle(Farben.lavendel)

            Tabelle(spalten: ["Nr.", "Aufgabe", "Antwort", ""]) {
                ForEach(Array(test.eintraege.enumerated()), id: \.offset) { i, e in
                    Tabellenzeile(nr: i, zellen: [
                        "\(i + 1)",
                        "\(e.aufgabe.a) \(e.aufgabe.rechenart.zeichen) \(e.aufgabe.b) = \(e.aufgabe.ergebnis)",
                        e.antwort.map(String.init) ?? "–",
                        e.bewertung.zeichen,
                    ])
                }
            }

            Losknopf(titel: "Fertig ✔️", aktion: fertig)
        }
        .padding()
    }
}

private let spaltenbreiten: [CGFloat] = [0.12, 0.48, 0.25, 0.15]

/// Weiße Karte mit lila Kopfzeile und abwechselnd getönten Zeilen.
struct Tabelle<Zeilen: View>: View {
    let spalten: [String]
    @ViewBuilder let zeilen: Zeilen

    var body: some View {
        VStack(spacing: 0) {
            GeometryReader { geo in
                HStack(spacing: 0) {
                    ForEach(Array(spalten.enumerated()), id: \.offset) { i, titel in
                        Text(titel).frame(width: geo.size.width * spaltenbreiten[i], alignment: .leading)
                    }
                }
                .frame(maxHeight: .infinity)
            }
            .frame(height: 40)
            .padding(.horizontal, 14)
            .font(.system(size: 16, weight: .bold, design: .rounded))
            .foregroundStyle(.white)
            .background(Farben.schullila)
            ScrollView { VStack(spacing: 0) { zeilen } }
        }
        .frame(maxWidth: 520)
        .background(Farben.karte)
        .clipShape(.rect(cornerRadius: 28))
        .shadow(color: Farben.schullila.opacity(0.1), radius: 12, y: 4)
    }
}

struct Tabellenzeile: View {
    let nr: Int
    let zellen: [String]

    var body: some View {
        GeometryReader { geo in
            HStack(spacing: 0) {
                ForEach(Array(zellen.enumerated()), id: \.offset) { i, zelle in
                    Text(zelle).frame(width: geo.size.width * spaltenbreiten[i], alignment: .leading)
                }
            }
            .frame(maxHeight: .infinity)
        }
        .frame(height: 44)
        .padding(.horizontal, 14)
        .font(.system(size: 18, design: .rounded))
        .monospacedDigit()
        .foregroundStyle(Farben.text)
        .background(nr % 2 == 1 ? Farben.lavendelHell : Farben.karte)
    }
}
