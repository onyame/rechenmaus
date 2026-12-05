import RechenmausKern
import SwiftUI

private enum Seite: Equatable {
    case auswahl
    case laeuft(Einstellung)
    case auswertung(Testergebnis)
    case meineTests
}

@main
struct RechenmausApp: App {
    private let speicher = Speicher.dokumente
    @State private var profil: Profil?
    @State private var seite = Seite.auswahl
    @State private var letzte: Einstellung?

    init() {
        _profil = State(initialValue: speicher.profilLaden())
    }

    var body: some Scene {
        WindowGroup {
            ZStack {
                Farben.hintergrund.ignoresSafeArea()
                if let profil {
                    // Seitenwechsel weich überblenden (bei „Bewegung reduzieren“ nur Überblenden)
                    inhalt(profil)
                        .id(seitenSchluessel)
                        .transition(bewegungReduzieren ? .opacity : .opacity.combined(with: .offset(x: 24)))
                } else {
                    Anmeldung { neu in
                        try? speicher.profilSpeichern(neu)
                        profil = neu
                    }
                }
            }
            .animation(.easeOut(duration: 0.22), value: seitenSchluessel)
            .foregroundStyle(Farben.text)
            .tint(Farben.schullila)
        }
    }

    @Environment(\.accessibilityReduceMotion) private var bewegungReduzieren

    private var seitenSchluessel: String {
        switch seite {
        case .auswahl: "auswahl"
        case .laeuft: "laeuft"
        case .auswertung: "auswertung"
        case .meineTests: "tests"
        }
    }

    @ViewBuilder
    private func inhalt(_ profil: Profil) -> some View {
        switch seite {
        case .auswahl:
            Auswahl(profil: profil, letzte: letzte, los: {
                letzte = $0
                seite = .laeuft($0)
            }, meineTests: { seite = .meineTests })
        case .laeuft(let e) where e.modus == .ueben:
            Ueben(rechenarten: e.rechenarten, zahlenraum: e.zahlenraum, antwortart: e.antwortart) { seite = .auswahl }
        case .laeuft(let e):
            Testlauf(profil: profil, einstellung: e, fertig: { test in
                try? speicher.testSpeichern(test)
                seite = .auswertung(test)
            }, abbrechen: { seite = .auswahl })
        case .auswertung(let test):
            Auswertung(test: test) { seite = .auswahl }
        case .meineTests:
            Testuebersicht(profil: profil, speicher: speicher) { seite = .auswahl }
        }
    }
}
