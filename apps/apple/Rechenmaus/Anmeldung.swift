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
            HStack(spacing: 16) {
                ForEach(Array(Profil.jahrgangsstufen), id: \.self) { s in
                    Button { stufe = s } label: {
                        VStack(spacing: 2) {
                            Text("\(s)")
                                .font(.system(size: 32, weight: .semibold, design: .rounded))
                            Text(Profil.jahrgangsname(s))
                                .font(.system(size: 14, weight: .medium, design: .rounded))
                        }
                    }
                        .frame(width: 88, height: 88)
                        .background(s == stufe ? Color.red.opacity(0.8) : .orange, in: .rect(cornerRadius: 20))
                        .overlay(RoundedRectangle(cornerRadius: 20).stroke(.primary, lineWidth: s == stufe ? 4 : 0))
                        .foregroundStyle(.white)
                        .accessibilityAddTraits(s == stufe ? .isSelected : [])
                }
            }

            Button {
                if let stufe {
                    fertig(Profil(eingabe: name, jahrgangsstufe: stufe, erstellt: Date.now.formatted(.iso8601.year().month().day())))
                }
            } label: {
                Text("Los geht's! ▶️")
                    .font(.title.weight(.semibold))
                    .padding(.horizontal, 24)
                    .padding(.vertical, 12)
            }
            .background(.teal, in: .rect(cornerRadius: 20))
            .foregroundStyle(.white)
            .disabled(!bereit)
            .opacity(bereit ? 1 : 0.4)
        }
        .padding()
    }
}

#Preview {
    Anmeldung { _ in }
}
