public enum Rechenart: Sendable {
    case plus
    case minus

    public var zeichen: String {
        switch self {
        case .plus: "+"
        case .minus: "−"
        }
    }
}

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
        }
    }

    public var text: String {
        "\(a) \(rechenart.zeichen) \(b) = ?"
    }

    public func istRichtig(_ antwort: Int) -> Bool {
        antwort == ergebnis
    }
}
