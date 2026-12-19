package pl.wypozyczalnia.domena;

/**
 * Wzorzec Fabryka: jedno miejsce tworzenia klientów i sprzętu. Nadaje unikalne id (K1, K2, ... i S1, S2, ...),
 * więc użytkownik nie wymyśla identyfikatorów, a kod nie rozsiewa po aplikacji ręcznego składania id.
 */
public class FabrykaEncji {

    public Klient nowyKlient(String imie) {
        return new Klient("?", imie); // celowo niedokończone: czerwony test
    }

    public Sprzet nowySprzet(String nazwa, Pieniadze stawkaDzienna) {
        return new Sprzet("?", nazwa, stawkaDzienna); // celowo niedokończone: czerwony test
    }
}
