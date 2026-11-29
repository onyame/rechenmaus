import Foundation
import RechenmausKern
import Testing

private struct Testfaelle: Decodable {
    struct Fall: Decodable {
        let eingabe: String
        let jahrgangsstufe: Int
        let anzeigename: String
        let id: String
        let jahrgangsname: String
        let markdown: String
    }

    let erstellt: String
    let faelle: [Fall]

    static func laden() throws -> Testfaelle {
        // ProfilTests.swift liegt in apps/apple/RechenmausKern/Tests/RechenmausKernTests/
        var projekt = URL(filePath: #filePath)
        for _ in 1...6 { projekt.deleteLastPathComponent() }
        let datei = projekt.appending(path: "shared/inhalte/testfaelle/profil.json")
        return try JSONDecoder().decode(Testfaelle.self, from: Data(contentsOf: datei))
    }
}

@Test func gemeinsameTestfaelle() throws {
    let testfaelle = try Testfaelle.laden()
    #expect(!testfaelle.faelle.isEmpty)
    for fall in testfaelle.faelle {
        let profil = Profil(eingabe: fall.eingabe, jahrgangsstufe: fall.jahrgangsstufe, erstellt: testfaelle.erstellt)
        #expect(profil.anzeigename == fall.anzeigename)
        #expect(profil.id == fall.id)
        #expect(profil.jahrgangsname == fall.jahrgangsname)
        #expect(profil.alsMarkdown == fall.markdown)
        #expect(Profil(markdown: fall.markdown) == profil)
    }
}

@Test func lehntDateienOhneProfilAb() {
    #expect(Profil(markdown: "# Notiz\n") == nil)
}

@Test func speichertUndLaedtProfil() throws {
    let ordner = FileManager.default.temporaryDirectory.appending(path: UUID().uuidString)
    defer { try? FileManager.default.removeItem(at: ordner) }
    let speicher = Speicher(wurzel: ordner)
    #expect(speicher.profilLaden() == nil)

    let profil = Profil(eingabe: "Özlem", jahrgangsstufe: 1, erstellt: "2026-11-29")
    try speicher.profilSpeichern(profil)
    #expect(speicher.profilLaden() == profil)
    #expect(FileManager.default.fileExists(atPath: ordner.appending(path: "Kinder/oezlem/Profil.md").path()))
}
