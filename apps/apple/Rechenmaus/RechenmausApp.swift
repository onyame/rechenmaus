import RechenmausKern
import SwiftUI

@main
struct RechenmausApp: App {
    private let speicher = Speicher.dokumente
    @State private var profil: Profil?

    init() {
        _profil = State(initialValue: speicher.profilLaden())
    }

    var body: some Scene {
        WindowGroup {
            if let profil {
                Startseite(profil: profil)
            } else {
                Anmeldung { neu in
                    try? speicher.profilSpeichern(neu)
                    profil = neu
                }
            }
        }
    }
}
