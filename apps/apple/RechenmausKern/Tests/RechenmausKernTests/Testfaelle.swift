import Foundation

/// Lädt eine Datei aus `shared/inhalte/testfaelle/`.
func testfall<T: Decodable>(_ name: String, als typ: T.Type) throws -> T {
    // Diese Datei liegt in apps/apple/RechenmausKern/Tests/RechenmausKernTests/
    var projekt = URL(filePath: #filePath)
    for _ in 1...6 { projekt.deleteLastPathComponent() }
    let datei = projekt.appending(path: "shared/inhalte/testfaelle/\(name)")
    return try JSONDecoder().decode(T.self, from: Data(contentsOf: datei))
}
