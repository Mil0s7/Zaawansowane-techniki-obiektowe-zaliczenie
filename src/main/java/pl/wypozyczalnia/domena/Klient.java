package pl.wypozyczalnia.domena;

/** Encja i korzeń agregatu: klient wypożyczalni. */
public class Klient extends Encja {

    private final String imie;

    public Klient(String id, String imie) {
        super(id);
        this.imie = imie;
    }

    public String imie() {
        return imie;
    }

    public void wypozycz(Sprzet sprzet) {
        // celowo pusta metoda: implementacja po czerwonym teście (TDD)
    }
}
