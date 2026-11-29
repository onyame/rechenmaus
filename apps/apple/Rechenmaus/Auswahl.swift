import RechenmausKern
import SwiftUI

struct Auswahl: View {
    let profil: Profil
    let los: (Rechenart, Int) -> Void

    @State private var rechenart = Rechenart.plus
    @State private var zahlenraum: Int

    init(profil: Profil, los: @escaping (Rechenart, Int) -> Void) {
        self.profil = profil
        self.los = los
        _zahlenraum = State(initialValue: Zahlenraum.fuer(jahrgangsstufe: profil.jahrgangsstufe))
    }

    var body: some View {
        VStack(spacing: 20) {
            Text("🐭 Hallo \(profil.anzeigename)!")
                .font(.system(size: 40, weight: .bold, design: .rounded))

            Text("🧮 Was möchtest du rechnen?")
                .font(.title)
            HStack(spacing: 8) {
                ForEach(Rechenart.allCases, id: \.self) { r in
                    Wahlknopf(oben: r.zeichen, unten: r.name, gewaehlt: r == rechenart) { rechenart = r }
                }
            }

            Text("🔢 Bis zu welcher Zahl?")
                .font(.title)
            HStack(spacing: 8) {
                ForEach(Zahlenraum.alle, id: \.self) { n in
                    Wahlknopf(oben: "\(n)", unten: "bis", gewaehlt: n == zahlenraum) { zahlenraum = n }
                }
            }

            Losknopf { los(rechenart, zahlenraum) }
        }
        .padding()
    }
}

#Preview {
    Auswahl(profil: Profil(eingabe: "Mia", jahrgangsstufe: 1, erstellt: "2026-11-29")) { _, _ in }
}
