package pl.wypozyczalnia.domena;

/**
 * Wzorzec Fabryka: jedno miejsce tworzenia klientów i sprzętu. Nadaje unikalne id (K1, K2, ... i S1, S2, ...),
 * więc użytkownik nie wymyśla identyfikatorów, a kod nie rozsiewa po aplikacji ręcznego składania id.
 */
public class FabrykaEncji {

    private int licznikKlientow;
    private int licznikSprzetu;

    public Klient nowyKlient(String imie) {
        licznikKlientow++;
        return new Klient("K" + licznikKlientow, imie);
    }

    public Sprzet nowySprzet(String nazwa, Pieniadze stawkaDzienna) {
        licznikSprzetu++;
        return new Sprzet("S" + licznikSprzetu, nazwa, stawkaDzienna);
    }
}
