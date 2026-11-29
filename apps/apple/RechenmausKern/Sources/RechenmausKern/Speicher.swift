import Foundation

/// Speichert die Daten als Markdown-Dateien, Aufbau wie in docs/Datenspeicherung.md:
/// `Kinder/<id>/Profil.md` und `Kinder/<id>/Einheiten/<datei>.md`
public struct Speicher: Sendable {
    public let wurzel: URL

    public init(wurzel: URL) {
        self.wurzel = wurzel
    }

    /// Dokumente-Ordner der App. Auf iOS in der Dateien-App sichtbar.
    public static var dokumente: Speicher {
        Speicher(wurzel: URL.documentsDirectory)
    }

    private var kinder: URL {
        wurzel.appending(path: "Kinder", directoryHint: .isDirectory)
    }

    public func profilLaden() -> Profil? {
        let ordner = (try? FileManager.default.contentsOfDirectory(at: kinder, includingPropertiesForKeys: nil)) ?? []
        for kind in ordner.sorted(by: { $0.lastPathComponent < $1.lastPathComponent }) {
            let datei = kind.appending(path: "Profil.md")
            if let text = try? String(contentsOf: datei, encoding: .utf8), let profil = Profil(markdown: text) {
                return profil
            }
        }
        return nil
    }

    public func profilSpeichern(_ profil: Profil) throws {
        let ordner = kinder.appending(path: profil.id, directoryHint: .isDirectory)
        try FileManager.default.createDirectory(at: ordner, withIntermediateDirectories: true)
        try profil.alsMarkdown.write(to: ordner.appending(path: "Profil.md"), atomically: true, encoding: .utf8)
    }

    private func einheiten(_ kindId: String) -> URL {
        kinder.appending(path: kindId, directoryHint: .isDirectory).appending(path: "Einheiten", directoryHint: .isDirectory)
    }

    public func testSpeichern(_ test: Testergebnis) throws {
        let ordner = einheiten(test.kindId)
        try FileManager.default.createDirectory(at: ordner, withIntermediateDirectories: true)
        try test.alsMarkdown.write(to: ordner.appending(path: test.dateiname), atomically: true, encoding: .utf8)
    }

    /// Alle gespeicherten Tests eines Kindes, neueste zuerst.
    public func testsLaden(_ kindId: String) -> [Zusammenfassung] {
        let dateien = (try? FileManager.default.contentsOfDirectory(at: einheiten(kindId), includingPropertiesForKeys: nil)) ?? []
        return dateien
            .filter { $0.pathExtension == "md" }
            .compactMap { (try? String(contentsOf: $0, encoding: .utf8)).flatMap(Zusammenfassung.init(markdown:)) }
            .sorted { $0.beginn > $1.beginn }
    }
}
