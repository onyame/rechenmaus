import RechenmausKern
import SwiftUI

struct Auswertung: View {
    let test: Testergebnis
    let fertig: () -> Void

    var body: some View {
        GeometryReader { geo in
            // Querformat: links die Zusammenfassung, rechts die Aufgabenliste
            if geo.size.width > geo.size.height && geo.size.height < 600 {
                HStack(alignment: .top, spacing: 16) {
                    VStack(spacing: 8) {
                        Spacer(minLength: 0)
                        zusammenfassung
                        Losknopf(titel: "Fertig", symbol: "checkmark", aktion: fertig)
                        Spacer(minLength: 0)
                    }
                    .frame(maxWidth: .infinity)
                    liste
                }
                .padding()
            } else {
                VStack(spacing: 10) {
                    zusammenfassung
                    liste
                    Losknopf(titel: "Fertig", symbol: "checkmark", aktion: fertig)
                }
                .padding()
            }
        }
    }

    @ViewBuilder
    private var zusammenfassung: some View {
        let z = test.zusammenfassung
        Text(z.offen > 0 ? "⏰ Die Zeit ist um!" : "🎉 Geschafft!")
            .font(.system(size: 30, weight: .heavy, design: .rounded))
            .foregroundStyle(Farben.schullila)
            .accessibilityLabel(ohneSchmuck(z.offen > 0 ? "⏰ Die Zeit ist um!" : "🎉 Geschafft!"))
        Text("\(z.richtig) von \(z.aufgaben) richtig")
            .font(.system(size: 42, weight: .black, design: .rounded))
            .foregroundStyle(Farben.schullila)
            .minimumScaleFactor(0.6)
        Text(z.richtig > 0 ? String(repeating: "🧀", count: z.richtig) : "🐭")
            .font(.title)
            .multilineTextAlignment(.center)
            .accessibilityLabel(anzahl(z.richtig, "Käsestück", "Käsestücke"))
        HStack(spacing: 12) {
            SymbolText(symbol: "checkmark.circle.fill", text: "\(z.richtig) richtig", farbe: Farben.richtig)
            SymbolText(symbol: "xmark.circle.fill", text: "\(z.falsch) falsch", farbe: Farben.falsch)
            SymbolText(symbol: "clock.fill", text: "\(z.offen) offen", farbe: Farben.offen)
        }
        Text("\(Rechenart.text(test.rechenarten)) bis \(test.zahlenraum) · \(test.antwortart.text)\nZeit: \(Markdown.minutenText(test.dauerSekunden)) von \(Markdown.minutenText(test.zeitSekunden)) Minuten")
            .font(.subheadline)
            .multilineTextAlignment(.center)
            .foregroundStyle(Farben.lavendel)
    }

    private var liste: some View {
        Tabelle(spalten: ["Nr.", "Aufgabe", "Antwort", ""]) {
            ForEach(Array(test.eintraege.enumerated()), id: \.offset) { i, e in
                Tabellenzeile(nr: i, zellen: [
                    "\(i + 1)",
                    "\(e.aufgabe.a) \(e.aufgabe.rechenart.zeichen) \(e.aufgabe.b) = \(e.aufgabe.ergebnis)",
                    e.antwort.map(String.init) ?? "–",
                ], bewertung: e.bewertung)
            }
        }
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
    var bewertung: Bewertung?

    var body: some View {
        GeometryReader { geo in
            HStack(spacing: 0) {
                ForEach(Array(zellen.enumerated()), id: \.offset) { i, zelle in
                    Text(zelle).frame(width: geo.size.width * spaltenbreiten[i], alignment: .leading)
                }
                if let bewertung {
                    bewertungsSymbol(bewertung)
                        .frame(width: geo.size.width * spaltenbreiten[zellen.count], alignment: .leading)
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

/// SF Symbol je Bewertung statt ✅/❌/⏰.
private func bewertungsSymbol(_ b: Bewertung) -> some View {
    let (symbol, farbe, text): (String, Color, String) = switch b {
    case .richtig: ("checkmark.circle.fill", Farben.richtig, "richtig")
    case .falsch: ("xmark.circle.fill", Farben.falsch, "falsch")
    case .offen: ("clock.fill", Farben.offen, "nicht beantwortet")
    }
    return Image(systemName: symbol)
        .font(.system(size: 22, weight: .bold))
        .foregroundStyle(farbe)
        .accessibilityLabel(text)
}
