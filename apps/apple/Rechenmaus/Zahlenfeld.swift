import RechenmausKern
import SwiftUI

/// Großes Zahlenfeld zum Eintippen des Ergebnisses. `kompakt`: kleinere Tasten bei wenig Höhe.
struct Zahlenfeld: View {
    @Binding var eingabe: String
    let zahlenraum: Int
    var kompakt = false
    let fertig: () -> Void

    private var abstand: CGFloat { kompakt ? 6 : 10 }
    private var tastenhoehe: CGFloat { kompakt ? 48 : 62 }

    var body: some View {
        VStack(spacing: abstand) {
            Text(eingabe.isEmpty ? " " : eingabe)
                .font(.system(size: kompakt ? 36 : 48, weight: .black, design: .rounded))
                .monospacedDigit()
                .foregroundStyle(Farben.schullila)
                .lineLimit(1)
                .minimumScaleFactor(0.5)
                .frame(minWidth: 150)
                .padding(.horizontal, 20)
                .background(Farben.karte, in: .rect(cornerRadius: 20))
                .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(Farben.kaese, lineWidth: 4))
                .accessibilityLabel("Deine Antwort")
                .accessibilityValue(eingabe.isEmpty ? "leer" : eingabe)
            ForEach([[1, 2, 3], [4, 5, 6], [7, 8, 9]], id: \.self) { reihe in
                HStack(spacing: abstand) {
                    ForEach(reihe, id: \.self) { z in
                        taste { ziffer("\(z)") } aktion: { eingabe = Zahlenraum.zifferAnhaengen(eingabe, z, bis: zahlenraum) }
                    }
                }
            }
            HStack(spacing: abstand) {
                taste(flaeche: Farben.lavendelHell, sockel: Farben.lavendel) {
                    Image(systemName: "delete.backward.fill").font(.system(size: 28, weight: .bold)).foregroundStyle(Farben.schullila)
                } aktion: { eingabe = String(eingabe.dropLast()) }
                    .accessibilityLabel("Löschen")
                taste { ziffer("0") } aktion: { eingabe = Zahlenraum.zifferAnhaengen(eingabe, 0, bis: zahlenraum) }
                taste(flaeche: Farben.richtig, sockel: Color(hex: 0x0F4D29)) {
                    Image(systemName: "checkmark").font(.system(size: 30, weight: .heavy)).foregroundStyle(.white)
                } aktion: { fertig() }
                    .disabled(eingabe.isEmpty)
                    .opacity(eingabe.isEmpty ? 0.35 : 1)
                    .accessibilityLabel("Fertig")
            }
        }
        // leichte Rückmeldung beim Tippen wie bei einer Tastatur
        .sensoryFeedback(.impact(weight: .light), trigger: eingabe)
    }

    private func ziffer(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 30, weight: .heavy, design: .rounded))
            .foregroundStyle(Farben.schullila)
            .minimumScaleFactor(0.5)
    }

    private func taste<Inhalt: View>(
        flaeche: Color = Farben.kaese,
        sockel: Color = Farben.kaeseDunkel,
        @ViewBuilder inhalt: () -> Inhalt,
        aktion: @escaping () -> Void
    ) -> some View {
        Button(action: aktion) {
            inhalt().frame(width: 84, height: tastenhoehe)
        }
        .buttonStyle(SockelStil(flaeche: flaeche, sockel: sockel, hoehe: 5))
    }
}
