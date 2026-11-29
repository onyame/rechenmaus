import SwiftUI

/// Farben aus shared/design/farben.json, abgeleitet vom Logo der KGS Mainzer Straße.
enum Farben {
    static let schullila = Color(hex: 0x332565)
    static let schullilaDunkel = Color(hex: 0x1F1640)
    static let lavendel = Color(hex: 0x6A5BB0)
    static let lavendelHell = Color(hex: 0xECE8F7)
    static let kaese = Color(hex: 0xFFC233)
    static let kaeseDunkel = Color(hex: 0xD99A00)
    static let hintergrund = Color(hex: 0xFFF8EC)
    static let karte = Color.white
    static let text = Color(hex: 0x2A2140)
    static let richtig = Color(hex: 0x1A7A43)
    static let falsch = Color(hex: 0xC42F36)
    static let offen = Color(hex: 0xA85607)
}

extension Color {
    init(hex: UInt32) {
        self.init(red: Double((hex >> 16) & 0xFF) / 255, green: Double((hex >> 8) & 0xFF) / 255, blue: Double(hex & 0xFF) / 255)
    }
}

/// Knopf, der beim Drücken auf seinen farbigen „Sockel“ sinkt.
struct SockelStil: ButtonStyle {
    let flaeche: Color
    let sockel: Color
    var ecken: CGFloat = 20
    var hoehe: CGFloat = 6

    func makeBody(configuration: Configuration) -> some View {
        let gedrueckt = configuration.isPressed
        configuration.label
            .background(flaeche, in: .rect(cornerRadius: ecken))
            .offset(y: gedrueckt ? hoehe : 0)
            .background(sockel, in: .rect(cornerRadius: ecken).offset(y: hoehe))
            .padding(.bottom, hoehe)
            .animation(.easeOut(duration: 0.08), value: gedrueckt)
    }
}

/// Großer Auswahlknopf mit Hauptzeile und kleiner Beschriftung. Gewählt: lila mit gelbem Ring.
struct Wahlknopf: View {
    let oben: String
    let unten: String
    let gewaehlt: Bool
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            VStack(spacing: 2) {
                Text(oben)
                    .font(.system(size: oben.count > 3 ? 24 : 32, weight: .heavy, design: .rounded))
                Text(unten)
                    .font(.system(size: 13, weight: .bold, design: .rounded))
            }
            .lineLimit(1)
            .minimumScaleFactor(0.7)
            .frame(maxWidth: 96, minHeight: 76)
            .frame(maxWidth: .infinity)
            .foregroundStyle(gewaehlt ? .white : Farben.schullila)
            .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(gewaehlt ? Farben.schullila : Farben.lavendel, lineWidth: 3))
        }
        .buttonStyle(SockelStil(flaeche: gewaehlt ? Farben.schullila : Farben.karte, sockel: gewaehlt ? Farben.schullilaDunkel : Farben.lavendelHell, hoehe: 4))
        .padding(3)
        .background(gewaehlt ? Farben.kaese : .clear, in: .rect(cornerRadius: 24))
        .frame(maxWidth: 104)
        .accessibilityAddTraits(gewaehlt ? .isSelected : [])
    }
}

/// Gelber Antwortknopf mit großer Zahl.
struct Antwortknopf: View {
    let antwort: Int
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            Text("\(antwort)")
                .font(.system(size: antwort >= 1000 ? 28 : 36, weight: .heavy, design: .rounded))
                .foregroundStyle(Farben.schullila)
                .frame(width: 100, height: 88)
        }
        .buttonStyle(SockelStil(flaeche: Farben.kaese, sockel: Farben.kaeseDunkel))
    }
}

/// Lila Hauptknopf, z. B. „Los geht's!“.
struct Losknopf: View {
    var titel = "Los geht's! ▶️"
    var aktiv = true
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            Text(titel)
                .font(.system(size: 26, weight: .heavy, design: .rounded))
                .foregroundStyle(.white)
                .padding(.horizontal, 32)
                .padding(.vertical, 14)
        }
        .buttonStyle(SockelStil(flaeche: Farben.schullila, sockel: Farben.schullilaDunkel, ecken: 40))
        .disabled(!aktiv)
        .opacity(aktiv ? 1 : 0.35)
    }
}

/// Weißer Knopf mit lila Rand.
struct Nebenknopf: View {
    let titel: String
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            Text(titel)
                .font(.system(size: 19, weight: .bold, design: .rounded))
                .foregroundStyle(Farben.schullila)
                .padding(.horizontal, 22)
                .padding(.vertical, 10)
                .background(Farben.karte, in: .capsule)
                .overlay(Capsule().strokeBorder(Farben.schullila, lineWidth: 3))
        }
        .buttonStyle(.plain)
    }
}

/// Runder Zurück-Knopf.
struct Zurueckknopf: View {
    let beschreibung: String
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            Text("⬅️")
                .font(.system(size: 24))
                .frame(width: 56, height: 56)
                .background(Farben.karte, in: .circle)
                .overlay(Circle().strokeBorder(Farben.lavendel, lineWidth: 3))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(beschreibung)
    }
}

/// Lila Kapsel für Zähler und Uhr.
struct Pille: View {
    let text: String
    var farbe = Farben.schullila

    var body: some View {
        Text(text)
            .font(.system(size: 22, weight: .heavy, design: .rounded))
            .monospacedDigit()
            .foregroundStyle(.white)
            .padding(.horizontal, 16)
            .padding(.vertical, 6)
            .background(farbe, in: .capsule)
    }
}

/// Weiße Karte mit runden Ecken.
struct Karte<Inhalt: View>: View {
    @ViewBuilder let inhalt: Inhalt

    var body: some View {
        VStack(spacing: 12) { inhalt }
            .padding(16)
            .frame(maxWidth: 520)
            .background(Farben.karte, in: .rect(cornerRadius: 28))
            .shadow(color: Farben.schullila.opacity(0.1), radius: 12, y: 4)
    }
}

/// Frage über einer Knopfreihe.
struct Frage: View {
    let text: String

    init(_ text: String) {
        self.text = text
    }

    var body: some View {
        Text(text)
            .font(.system(size: 22, weight: .bold, design: .rounded))
            .foregroundStyle(Farben.schullila)
            .multilineTextAlignment(.center)
    }
}

/// Lila Kopfleiste mit weißem Schullogo und Begrüßung.
struct Kopf: View {
    let text: String

    var body: some View {
        HStack(spacing: 14) {
            Image("KGSLogoWeiss")
                .resizable()
                .scaledToFit()
                .frame(width: 70, height: 64)
                .accessibilityLabel("Logo der KGS Mainzer Straße")
            Text(text)
                .font(.system(size: 30, weight: .heavy, design: .rounded))
                .foregroundStyle(.white)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .frame(maxWidth: 520)
        .background(Farben.schullila, in: .rect(cornerRadius: 28))
        .background(Farben.schullilaDunkel, in: .rect(cornerRadius: 28).offset(y: 6))
        .padding(.bottom, 6)
    }
}

/// Große lila Aufgabe, z. B. „3 + 4 = ?“.
struct Aufgabentext: View {
    let text: String

    var body: some View {
        Text(text)
            .font(.system(size: 64, weight: .black, design: .rounded))
            .foregroundStyle(Farben.schullila)
            .monospacedDigit()
            .minimumScaleFactor(0.5)
            .lineLimit(1)
    }
}
