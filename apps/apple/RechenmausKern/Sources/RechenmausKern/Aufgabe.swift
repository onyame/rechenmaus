public enum Rechenart: String, CaseIterable, Sendable {
    case plus
    case minus
    case mal
    case geteilt

    public var zeichen: String {
        switch self {
        case .plus: "+"
        case .minus: "−"
        case .mal: "·"
        case .geteilt: ":"
        }
    }

    public var name: String {
        switch self {
        case .plus: "Plus"
        case .minus: "Minus"
        case .mal: "Mal"
        case .geteilt: "Geteilt"
        }
    }

    public var fachbegriff: String {
        switch self {
        case .plus: "Addition"
        case .minus: "Subtraktion"
        case .mal: "Multiplikation"
        case .geteilt: "Division"
        }
    }
}

extension Rechenart {
    /// Rechenarten ohne Doppelte in fester Reihenfolge: Plus, Minus, Mal, Geteilt.
    public static func sortiert(_ rechenarten: some Sequence<Rechenart>) -> [Rechenart] {
        let menge = Set(rechenarten)
        return allCases.filter(menge.contains)
    }

    /// z. B. „Plus“, „Plus und Minus“, „Plus, Minus und Mal“
    public static func text(_ rechenarten: some Sequence<Rechenart>) -> String {
        let namen = sortiert(rechenarten).map(\.name)
        return namen.count == 1 ? namen[0] : namen.dropLast().joined(separator: ", ") + " und " + (namen.last ?? "")
    }
}

/// Wie das Kind antwortet: aus drei Antworten auswählen oder auf dem Zahlenfeld eintippen.
public enum Antwortart: String, CaseIterable, Sendable {
    case auswahl
    case eingabe

    public var text: String {
        switch self {
        case .auswahl: "aus drei ausgewählt"
        case .eingabe: "eingetippt"
        }
    }
}

public enum Zahlenraum {
    public static let alle = [10, 20, 100, 1000]

    /// Höchstzahl der Ziffern bei der Eingabe, z. B. 4 für den Zahlenraum bis 1000.
    public static func maxStellen(_ n: Int) -> Int {
        String(n).count
    }

    /// Hängt eine Ziffer an die Eingabe an: ohne führende Null und höchstens so lang wie der Zahlenraum.
    public static func zifferAnhaengen(_ eingabe: String, _ ziffer: Int, bis n: Int) -> String {
        let neu = eingabe == "0" ? "\(ziffer)" : eingabe + "\(ziffer)"
        return neu.count <= maxStellen(n) ? neu : eingabe
    }

    /// Vorgewählter Zahlenraum je Jahrgang.
    public static func fuer(jahrgangsstufe: Int) -> Int {
        switch jahrgangsstufe {
        case 1: 20
        case 2: 100
        default: 1000
        }
    }
}

/// Höchster Wert für einen Faktor bei Mal und für den Teiler bei Geteilt.
private let einmaleins = 10

public struct Aufgabe: Sendable, Equatable {
    public let a: Int
    public let b: Int
    public let rechenart: Rechenart

    public init(a: Int, b: Int, rechenart: Rechenart) {
        self.a = a
        self.b = b
        self.rechenart = rechenart
    }

    public var ergebnis: Int {
        switch rechenart {
        case .plus: a + b
        case .minus: a - b
        case .mal: a * b
        case .geteilt: a / b
        }
    }

    public var text: String {
        "\(a) \(rechenart.zeichen) \(b) = ?"
    }

    public func istRichtig(_ antwort: Int) -> Bool {
        antwort == ergebnis
    }

    public func istGueltig(bis n: Int) -> Bool {
        guard a >= 0, b >= 0 else { return false }
        switch rechenart {
        case .plus: return a + b <= n
        case .minus: return b <= a && a <= n
        case .mal: return a * b <= n && min(a, b) <= einmaleins
        case .geteilt: return (1...einmaleins).contains(b) && a <= n && a % b == 0
        }
    }

    /// Drei verschiedene Antworten zwischen 0 und n, darunter das richtige Ergebnis.
    public func antwortmoeglichkeiten(bis n: Int, zufall: inout some RandomNumberGenerator) -> [Int] {
        let richtig = ergebnis
        let abstaende = n >= 100 ? [1, 2, 10] : [1, 2]
        var kandidaten: [Int] = []
        for d in abstaende {
            for z in [richtig - d, richtig + d] where (0...n).contains(z) && !kandidaten.contains(z) {
                kandidaten.append(z)
            }
        }
        let falsch = kandidaten.shuffled(using: &zufall).prefix(2)
        return ([richtig] + falsch).shuffled(using: &zufall)
    }

    public func antwortmoeglichkeiten(bis n: Int) -> [Int] {
        var zufall = SystemRandomNumberGenerator()
        return antwortmoeglichkeiten(bis: n, zufall: &zufall)
    }

    public static func erzeugen(_ rechenart: Rechenart, bis n: Int, zufall: inout some RandomNumberGenerator) -> Aufgabe {
        switch rechenart {
        case .plus:
            let summe = Int.random(in: 1...n, using: &zufall)
            let a = Int.random(in: 0...summe, using: &zufall)
            return Aufgabe(a: a, b: summe - a, rechenart: rechenart)
        case .minus:
            let a = Int.random(in: 1...n, using: &zufall)
            return Aufgabe(a: a, b: Int.random(in: 0...a, using: &zufall), rechenart: rechenart)
        case .mal:
            let klein = Int.random(in: 1...min(einmaleins, n), using: &zufall)
            let gross = Int.random(in: 1...(n / klein), using: &zufall)
            return Bool.random(using: &zufall)
                ? Aufgabe(a: klein, b: gross, rechenart: rechenart)
                : Aufgabe(a: gross, b: klein, rechenart: rechenart)
        case .geteilt:
            let b = Int.random(in: 1...min(einmaleins, n), using: &zufall)
            let q = Int.random(in: 1...(n / b), using: &zufall)
            return Aufgabe(a: b * q, b: b, rechenart: rechenart)
        }
    }

    /// Aufgabe mit einer zufällig gewählten Rechenart aus der Auswahl.
    public static func erzeugen(aus rechenarten: [Rechenart], bis n: Int) -> Aufgabe {
        erzeugen(rechenarten.randomElement() ?? .plus, bis: n)
    }

    public static func erzeugen(_ rechenart: Rechenart, bis n: Int) -> Aufgabe {
        var zufall = SystemRandomNumberGenerator()
        return erzeugen(rechenart, bis: n, zufall: &zufall)
    }
}
