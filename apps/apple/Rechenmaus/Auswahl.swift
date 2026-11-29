import RechenmausKern
import SwiftUI

enum Modus {
    case ueben, test
}

struct Einstellung: Equatable {
    var modus: Modus
    var rechenart: Rechenart
    var zahlenraum: Int
    var anzahl: Int
    var minuten: Int
}

struct Auswahl: View {
    let profil: Profil
    let los: (Einstellung) -> Void
    let meineTests: () -> Void

    @State private var e: Einstellung

    init(profil: Profil, los: @escaping (Einstellung) -> Void, meineTests: @escaping () -> Void) {
        self.profil = profil
        self.los = los
        self.meineTests = meineTests
        _e = State(initialValue: Einstellung(
            modus: .ueben, rechenart: .plus, zahlenraum: Zahlenraum.fuer(jahrgangsstufe: profil.jahrgangsstufe), anzahl: 10, minuten: 5
        ))
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Text("🐭 Hallo \(profil.anzeigename)!")
                    .font(.system(size: 40, weight: .bold, design: .rounded))

                HStack(spacing: 8) {
                    Wahlknopf(oben: "🏋️", unten: "Üben", gewaehlt: e.modus == .ueben) { e.modus = .ueben }
                    Wahlknopf(oben: "📝", unten: "Test", gewaehlt: e.modus == .test) { e.modus = .test }
                }

                Text("🧮 Was möchtest du rechnen?").font(.title2)
                HStack(spacing: 8) {
                    ForEach(Rechenart.allCases, id: \.self) { r in
                        Wahlknopf(oben: r.zeichen, unten: r.name, gewaehlt: r == e.rechenart) { e.rechenart = r }
                    }
                }

                Text("🔢 Bis zu welcher Zahl?").font(.title2)
                HStack(spacing: 8) {
                    ForEach(Zahlenraum.alle, id: \.self) { n in
                        Wahlknopf(oben: "\(n)", unten: "bis", gewaehlt: n == e.zahlenraum) { e.zahlenraum = n }
                    }
                }

                if e.modus == .test {
                    Text("📋 Wie viele Aufgaben?").font(.title2)
                    HStack(spacing: 8) {
                        ForEach(Testoptionen.anzahlen, id: \.self) { n in
                            Wahlknopf(oben: "\(n)", unten: "Aufgaben", gewaehlt: n == e.anzahl) { e.anzahl = n }
                        }
                    }
                    Text("⏱️ Wie viel Zeit?").font(.title2)
                    HStack(spacing: 8) {
                        ForEach(Testoptionen.zeitenMinuten, id: \.self) { m in
                            Wahlknopf(oben: "\(m)", unten: "Minuten", gewaehlt: m == e.minuten) { e.minuten = m }
                        }
                    }
                }

                Losknopf { los(e) }
                Button("📊 Meine Tests", action: meineTests)
                    .font(.title3.weight(.semibold))
                    .tint(.teal)
                    .buttonStyle(.bordered)
            }
            .padding()
            .frame(maxWidth: .infinity)
        }
    }
}

#Preview {
    Auswahl(profil: Profil(eingabe: "Mia", jahrgangsstufe: 1, erstellt: "2026-11-29"), los: { _ in }, meineTests: {})
}
