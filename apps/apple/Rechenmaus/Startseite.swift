import RechenmausKern
import SwiftUI

struct Startseite: View {
    let profil: Profil
    private let aufgabe = Aufgabe(a: 3, b: 4, rechenart: .plus)
    private let antworten = [6, 7, 8]
    @State private var rueckmeldung = ""

    var body: some View {
        VStack(spacing: 24) {
            Text("🐭 Hallo \(profil.anzeigename)!")
                .font(.largeTitle)
            Text(aufgabe.text)
                .font(.system(size: 64, weight: .bold, design: .rounded))
            HStack(spacing: 16) {
                ForEach(antworten, id: \.self) { antwort in
                    Button("\(antwort)") {
                        rueckmeldung = aufgabe.istRichtig(antwort) ? "Super! 🧀" : "Versuch es noch mal!"
                    }
                    .font(.system(size: 32, weight: .semibold, design: .rounded))
                    .frame(width: 88, height: 88)
                    .background(.orange, in: .rect(cornerRadius: 20))
                    .foregroundStyle(.white)
                }
            }
            Text(rueckmeldung)
                .font(.title2)
                .frame(minHeight: 32)
        }
        .padding()
    }
}

#Preview {
    Startseite(profil: Profil(eingabe: "Mia", jahrgangsstufe: 1, erstellt: "2026-11-29"))
}
