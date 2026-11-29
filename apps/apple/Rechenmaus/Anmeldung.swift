import RechenmausKern
import SwiftUI

struct Anmeldung: View {
    let fertig: (Profil) -> Void

    @State private var name = ""
    @State private var stufe: Int?

    private var bereit: Bool {
        !Profil.bereinigeName(name).isEmpty && stufe != nil
    }

    var body: some View {
        VStack(spacing: 20) {
            Text("🐭 Hallo!")
                .font(.system(size: 44, weight: .bold, design: .rounded))

            Text("✏️ Wie heißt du?")
                .font(.title)
            TextField("", text: $name)
                .font(.system(size: 32, design: .rounded))
                .multilineTextAlignment(.center)
                .textInputAutocapitalization(.words)
                .autocorrectionDisabled()
                .padding(12)
                .frame(maxWidth: 320)
                .overlay(RoundedRectangle(cornerRadius: 16).stroke(.orange, lineWidth: 3))
                .onChange(of: name) {
                    if name.count > Profil.maxNamenslaenge { name = String(name.prefix(Profil.maxNamenslaenge)) }
                }

            Text("🎒 In welche Klasse gehst du?")
                .font(.title)
            HStack(spacing: 8) {
                ForEach(Array(Profil.jahrgangsstufen), id: \.self) { s in
                    Wahlknopf(oben: "\(s)", unten: Profil.jahrgangsname(s), gewaehlt: s == stufe) { stufe = s }
                }
            }

            Losknopf(aktiv: bereit) {
                if let stufe {
                    fertig(Profil(eingabe: name, jahrgangsstufe: stufe, erstellt: Date.now.formatted(.iso8601.year().month().day())))
                }
            }
        }
        .padding()
    }
}

#Preview {
    Anmeldung { _ in }
}
