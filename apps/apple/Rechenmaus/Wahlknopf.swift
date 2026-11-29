import SwiftUI

/// Großer Auswahlknopf mit Hauptzeile und kleiner Beschriftung darunter.
struct Wahlknopf: View {
    let oben: String
    let unten: String
    let gewaehlt: Bool
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            VStack(spacing: 2) {
                Text(oben)
                    .font(.system(size: oben.count > 3 ? 24 : 32, weight: .semibold, design: .rounded))
                Text(unten)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
            }
            .frame(width: 80, height: 80)
            .background(gewaehlt ? Color.red.opacity(0.8) : .orange, in: .rect(cornerRadius: 20))
            .overlay(RoundedRectangle(cornerRadius: 20).stroke(.primary, lineWidth: gewaehlt ? 4 : 0))
            .foregroundStyle(.white)
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(gewaehlt ? .isSelected : [])
    }
}

/// Grüner Knopf „Los geht's!“.
struct Losknopf: View {
    var aktiv = true
    let aktion: () -> Void

    var body: some View {
        Button(action: aktion) {
            Text("Los geht's! ▶️")
                .font(.title.weight(.semibold))
                .padding(.horizontal, 24)
                .padding(.vertical, 12)
                .background(.teal, in: .rect(cornerRadius: 20))
                .foregroundStyle(.white)
        }
        .buttonStyle(.plain)
        .disabled(!aktiv)
        .opacity(aktiv ? 1 : 0.4)
    }
}
