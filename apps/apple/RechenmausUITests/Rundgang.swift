import XCTest

/// Geht einmal durch die ganze App und speichert Screenshots (für Prüfungen von Hand).
/// Screenshots hängen am Testergebnis (.xcresult); im Simulator zusätzlich als Dateien im Ordner FOTOS
/// (beim Start mit TEST_RUNNER_FOTOS=… setzen).
/// Erwartet eine frisch installierte App (ohne Profil).
@MainActor
final class Rundgang: XCTestCase {
    private let app = XCUIApplication()

    /// Screenshot als Anhang im Testergebnis (auch auf echten Geräten) und, falls FOTOS gesetzt ist, als Datei.
    private func foto(_ name: String) {
        Thread.sleep(forTimeInterval: 0.6)
        let bild = XCUIScreen.main.screenshot()
        let anhang = XCTAttachment(screenshot: bild)
        anhang.name = name
        anhang.lifetime = .keepAlways
        add(anhang)
        guard let ordner = ProcessInfo.processInfo.environment["FOTOS"] else { return }
        try? bild.pngRepresentation.write(to: URL(filePath: ordner).appending(path: "\(name).png"))
    }

    private func knopf(_ name: String) -> XCUIElement {
        app.buttons[name].firstMatch
    }

    /// Rechenarten sind an- und abwählbar und erscheinen deshalb als Schalter.
    private func schalter(_ name: String) -> XCUIElement {
        app.switches[name].firstMatch
    }

    /// Ergebnis der angezeigten Aufgabe, gelesen aus der VoiceOver-Beschreibung („38 plus 18 gleich?“).
    private func ergebnis() -> Int {
        let aufgabe = app.staticTexts.matching(NSPredicate(format: "label ENDSWITH 'gleich?'")).firstMatch
        XCTAssertTrue(aufgabe.waitForExistence(timeout: 3))
        let teile = aufgabe.label.split(separator: " ").map(String.init)
        let a = Int(teile[0])!, b = Int(teile[teile.count - 2])!
        switch teile[1...].prefix(while: { Int($0) == nil }).joined(separator: " ") {
        case "plus": return a + b
        case "minus": return a - b
        case "mal": return a * b
        default: return a / b
        }
    }

    private func eintippen(_ zahl: Int) {
        for ziffer in String(zahl) { knopf(String(ziffer)).tap() }
        knopf("Fertig").tap()
    }

    func testRundgang() {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .portrait
        app.launch()
        foto("01-anmeldung")

        let feld = app.textFields.firstMatch
        XCTAssertTrue(feld.waitForExistence(timeout: 5))
        feld.tap()
        feld.typeText("Mia")
        knopf("1. Klasse, Ersti").tap()
        foto("02-anmeldung-ausgefuellt")
        knopf("Los geht's").tap()
        XCTAssertTrue(knopf("Üben").waitForExistence(timeout: 3))
        foto("03-auswahl")

        // Üben mit Auswählen: erst falsch, dann richtig
        knopf("Los geht's").tap()
        let richtig = ergebnis()
        app.buttons.matching(NSPredicate(format: "label MATCHES '[0-9]+' AND label != %@", "\(richtig)")).firstMatch.tap()
        foto("04-ueben-falsch")
        knopf("\(richtig)").tap()
        Thread.sleep(forTimeInterval: 0.1)
        foto("05-ueben-richtig")
        knopf("Zurück zur Auswahl").tap()

        // Üben mit Zahlenfeld, hochkant und quer
        knopf("Eintippen").tap()
        knopf("Los geht's").tap()
        eintippen(ergebnis() + 1)
        foto("06-zahlenfeld-falsch")
        XCUIDevice.shared.orientation = .landscapeLeft
        Thread.sleep(forTimeInterval: 1)
        foto("07-zahlenfeld-quer")
        eintippen(ergebnis())
        XCUIDevice.shared.orientation = .portrait
        Thread.sleep(forTimeInterval: 1)
        knopf("Zurück zur Auswahl").tap()

        // Test mit 5 Aufgaben in 1 Minute, Zahlenfeld
        knopf("Test").tap()
        XCTAssertEqual(schalter("Plus").value as? String, "ein")
        schalter("Minus").tap()
        XCTAssertEqual(schalter("Minus").value as? String, "ein")
        knopf("5 Aufgaben").tap()
        knopf("1 Minute").tap()
        foto("08-auswahl-test")
        knopf("Los geht's").tap()
        foto("09-test")
        for nr in 0..<5 {
            let wert = ergebnis()
            eintippen(nr == 1 ? wert + 1 : wert)
        }
        XCTAssertTrue(app.staticTexts["4 von 5 richtig"].waitForExistence(timeout: 3))
        foto("10-auswertung")
        knopf("Fertig").tap()
        knopf("Meine Tests").tap()
        foto("11-meine-tests")
        knopf("Zurück zur Auswahl").tap()

        // Rückfrage beim Abbrechen
        knopf("Los geht's").tap()
        knopf("Test abbrechen").tap()
        XCTAssertTrue(app.alerts["Test abbrechen?"].waitForExistence(timeout: 3))
        foto("12-rueckfrage")
        app.alerts.buttons["Weiter rechnen"].tap()
        knopf("Test abbrechen").tap()
        app.alerts.buttons["Abbrechen"].tap()
        XCTAssertTrue(knopf("Üben").waitForExistence(timeout: 3))
    }
}
