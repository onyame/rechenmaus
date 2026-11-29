import RechenmausKern
import SwiftUI

/// Großes Zahlenfeld zum Eintippen des Ergebnisses.
struct Zahlenfeld: View {
    @Binding var eingabe: String
    let zahlenraum: Int
    let fertig: () -> Void

    var body: some View {
        VStack(spacing: 10) {
            Text(eingabe.isEmpty ? " " : eingabe)
                .font(.system(size: 48, weight: .black, design: .rounded))
                .monospacedDigit()
                .foregroundStyle(Farben.schullila)
                .frame(minWidth: 150)
                .padding(.horizontal, 20)
                .background(Farben.karte, in: .rect(cornerRadius: 20))
                .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(Farben.kaese, lineWidth: 4))
                .accessibilityLabel("Deine Antwort: \(eingabe)")
            ForEach([[1, 2, 3], [4, 5, 6], [7, 8, 9]], id: \.self) { reihe in
                HStack(spacing: 10) {
                    ForEach(reihe, id: \.self) { z in
                        taste("\(z)") { eingabe = Zahlenraum.zifferAnhaengen(eingabe, z, bis: zahlenraum) }
                    }
                }
            }
            HStack(spacing: 10) {
                taste("⌫", flaeche: Farben.lavendelHell, sockel: Farben.lavendel) { eingabe = String(eingabe.dropLast()) }
                    .accessibilityLabel("Löschen")
                taste("0") { eingabe = Zahlenraum.zifferAnhaengen(eingabe, 0, bis: zahlenraum) }
                taste("✔", flaeche: Farben.richtig, sockel: Color(hex: 0x0F4D29), schrift: .white, aktion: fertig)
                    .disabled(eingabe.isEmpty)
                    .opacity(eingabe.isEmpty ? 0.35 : 1)
                    .accessibilityLabel("Fertig")
            }
        }
    }

    private func taste(
        _ text: String,
        flaeche: Color = Farben.kaese,
        sockel: Color = Farben.kaeseDunkel,
        schrift: Color = Farben.schullila,
        aktion: @escaping () -> Void
    ) -> some View {
        Button(action: aktion) {
            Text(text)
                .font(.system(size: 30, weight: .heavy, design: .rounded))
                .foregroundStyle(schrift)
                .frame(width: 84, height: 62)
        }
        .buttonStyle(SockelStil(flaeche: flaeche, sockel: sockel, hoehe: 5))
    }
}
