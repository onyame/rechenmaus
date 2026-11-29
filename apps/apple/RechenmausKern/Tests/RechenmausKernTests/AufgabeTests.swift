import RechenmausKern
import Testing

@Test func rechnetPlusUndMinus() {
    #expect(Aufgabe(a: 3, b: 4, rechenart: .plus).ergebnis == 7)
    #expect(Aufgabe(a: 9, b: 5, rechenart: .minus).ergebnis == 4)
}

@Test func prueftDieAntwort() {
    let aufgabe = Aufgabe(a: 2, b: 2, rechenart: .plus)
    #expect(aufgabe.istRichtig(4))
    #expect(!aufgabe.istRichtig(5))
}
