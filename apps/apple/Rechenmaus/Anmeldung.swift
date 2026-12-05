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
        ScrollView {
        VStack(spacing: 18) {
            Image("KGSLogoLila")
                .resizable()
                .scaledToFit()
                .frame(height: 170)
                .accessibilityLabel("Logo der KGS Mainzer Straße")
            Text("Hallo! 🐭")
                .font(.system(size: 40, weight: .heavy, design: .rounded))
                .foregroundStyle(Farben.schullila)

            Karte {
            Frage("✏️ Wie heißt du?")
            TextField("", text: $name)
                .font(.system(size: 32, weight: .bold, design: .rounded))
                .foregroundStyle(Farben.schullila)
                .multilineTextAlignment(.center)
                .textInputAutocapitalization(.words)
                .autocorrectionDisabled()
                .padding(12)
                .overlay(RoundedRectangle(cornerRadius: 20).strokeBorder(Farben.lavendel, lineWidth: 3))
                .onChange(of: name) {
                    if name.count > Profil.maxNamenslaenge { name = String(name.prefix(Profil.maxNamenslaenge)) }
                }

            Frage("🎒 In welche Klasse gehst du?")
            HStack(spacing: 6) {
                ForEach(Array(Profil.jahrgangsstufen), id: \.self) { s in
                    Wahlknopf(oben: "\(s)", unten: Profil.jahrgangsname(s), gewaehlt: s == stufe, beschreibung: "\(s). Klasse, \(Profil.jahrgangsname(s))") { stufe = s }
                }
            }

            }

            Losknopf(aktiv: bereit) {
                if let stufe {
                    fertig(Profil(eingabe: name, jahrgangsstufe: stufe, erstellt: Date.now.formatted(.iso8601.year().month().day())))
                }
            }
        }
        .padding()
        .frame(maxWidth: .infinity)
        }
    }
}

#Preview {
    Anmeldung { _ in }
}
