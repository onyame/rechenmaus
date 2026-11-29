import RechenmausKern
import SwiftUI

private struct Uebung: Equatable {
    let rechenart: Rechenart
    let zahlenraum: Int
}

@main
struct RechenmausApp: App {
    private let speicher = Speicher.dokumente
    @State private var profil: Profil?
    @State private var uebung: Uebung?

    init() {
        _profil = State(initialValue: speicher.profilLaden())
    }

    var body: some Scene {
        WindowGroup {
            if let profil {
                if let uebung {
                    Ueben(rechenart: uebung.rechenart, zahlenraum: uebung.zahlenraum) { self.uebung = nil }
                } else {
                    Auswahl(profil: profil) { r, n in uebung = Uebung(rechenart: r, zahlenraum: n) }
                }
            } else {
                Anmeldung { neu in
                    try? speicher.profilSpeichern(neu)
                    profil = neu
                }
            }
        }
    }
}
