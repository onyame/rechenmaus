import RechenmausKern
import SwiftUI

enum Modus {
    case ueben, test
}

struct Einstellung: Equatable {
    var modus: Modus
    var rechenarten: [Rechenart]
    var zahlenraum: Int
    var antwortart: Antwortart
    var anzahl: Int
    var minuten: Int
}

struct Auswahl: View {
    let profil: Profil
    let los: (Einstellung) -> Void
    let meineTests: () -> Void

    @State private var e: Einstellung

    /// `letzte`: zuletzt gewählte Einstellung; beim ersten Mal Vorauswahl nach Jahrgang
    init(profil: Profil, letzte: Einstellung?, los: @escaping (Einstellung) -> Void, meineTests: @escaping () -> Void) {
        self.profil = profil
        self.los = los
        self.meineTests = meineTests
        _e = State(initialValue: letzte ?? Einstellung(
            modus: .ueben, rechenarten: [.plus], zahlenraum: Zahlenraum.fuer(jahrgangsstufe: profil.jahrgangsstufe),
            antwortart: .auswahl, anzahl: 10, minuten: 5
        ))
    }

    @Environment(\.horizontalSizeClass) private var breite

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Kopf(text: "Hallo \(profil.anzeigename)! 🐭")

                HStack(spacing: 6) {
                    Wahlknopf(oben: "🏋️", unten: "Üben", gewaehlt: e.modus == .ueben, beschreibung: "Üben") { e.modus = .ueben }
                    Wahlknopf(oben: "📝", unten: "Test", gewaehlt: e.modus == .test, beschreibung: "Test") { e.modus = .test }
                }

                // iPad im Testmodus: Rechnen- und Test-Karte nebeneinander
                if e.modus == .test && breite == .regular {
                    HStack(alignment: .top, spacing: 16) {
                        rechnenKarte
                        testKarte
                    }
                    .frame(maxWidth: 1060)
                } else {
                    rechnenKarte
                    if e.modus == .test { testKarte }
                }

                Losknopf { los(e) }
                Nebenknopf(titel: "📊 Meine Tests", aktion: meineTests)
            }
            .padding()
            .frame(maxWidth: .infinity)
        }
    }

    private var rechnenKarte: some View {
        Karte {
            Frage("🧮 Was möchtest du rechnen?")
            Text("Du kannst mehrere wählen.")
                .font(.system(size: 15, weight: .semibold, design: .rounded))
                .foregroundStyle(Farben.lavendel)
            HStack(spacing: 6) {
                ForEach(Rechenart.allCases, id: \.self) { r in
                    Wahlknopf(oben: r.zeichen, unten: r.name, gewaehlt: e.rechenarten.contains(r), beschreibung: r.name, mehrfach: true) { umschalten(r) }
                }
            }

            Frage("🔢 Bis zu welcher Zahl?")
            HStack(spacing: 6) {
                ForEach(Zahlenraum.alle, id: \.self) { n in
                    Wahlknopf(oben: "\(n)", unten: "bis", gewaehlt: n == e.zahlenraum, beschreibung: "bis \(n)") { e.zahlenraum = n }
                }
            }

            Frage("✍️ Wie möchtest du antworten?")
            HStack(spacing: 6) {
                Wahlknopf(oben: "👆", unten: "Auswählen", gewaehlt: e.antwortart == .auswahl, beschreibung: "Auswählen") { e.antwortart = .auswahl }
                Wahlknopf(oben: "🔢", unten: "Eintippen", gewaehlt: e.antwortart == .eingabe, beschreibung: "Eintippen") { e.antwortart = .eingabe }
            }
        }
    }

    private var testKarte: some View {
        Karte {
            Frage("📋 Wie viele Aufgaben?")
            HStack(spacing: 6) {
                ForEach(Testoptionen.anzahlen, id: \.self) { n in
                    Wahlknopf(oben: "\(n)", unten: "Aufgaben", gewaehlt: n == e.anzahl, beschreibung: anzahl(n, "Aufgabe", "Aufgaben")) { e.anzahl = n }
                }
            }
            Frage("⏱️ Wie viel Zeit?")
            HStack(spacing: 6) {
                ForEach(Testoptionen.zeitenMinuten, id: \.self) { m in
                    Wahlknopf(oben: "\(m)", unten: "Minuten", gewaehlt: m == e.minuten, beschreibung: anzahl(m, "Minute", "Minuten")) { e.minuten = m }
                }
            }
        }
    }
}

extension Auswahl {
    /// Mehrfachauswahl: an- und abwählen, mindestens eine Rechenart bleibt gewählt.
    private func umschalten(_ r: Rechenart) {
        if !e.rechenarten.contains(r) {
            e.rechenarten = Rechenart.sortiert(e.rechenarten + [r])
        } else if e.rechenarten.count > 1 {
            e.rechenarten.removeAll { $0 == r }
        }
    }
}

#Preview {
    Auswahl(profil: Profil(eingabe: "Mia", jahrgangsstufe: 1, erstellt: "2026-11-29"), letzte: nil, los: { _ in }, meineTests: {})
}
