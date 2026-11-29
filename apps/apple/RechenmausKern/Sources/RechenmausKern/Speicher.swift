import Foundation

/// Speichert die Daten als Markdown-Dateien, Aufbau wie in docs/Datenspeicherung.md:
/// `Kinder/<id>/Profil.md`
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
}
