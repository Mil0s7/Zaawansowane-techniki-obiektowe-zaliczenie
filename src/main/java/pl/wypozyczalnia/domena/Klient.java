package pl.wypozyczalnia.domena;

import java.util.ArrayList;
import java.util.List;

/** Encja i korzeń agregatu: klient wypożyczalni. */
public class Klient extends Encja {

    private static final int LIMIT_WYPOZYCZEN = 3;

    private final String imie;
    private final List<Sprzet> wypozyczoneSprzety = new ArrayList<>();
    private int zakonczoneWypozyczenia;

    public Klient(String id, String imie) {
        super(id);
        this.imie = imie;
    }

    public String imie() {
        return imie;
    }

    public void wypozycz(Sprzet sprzet) {
        if (wypozyczoneSprzety.size() >= LIMIT_WYPOZYCZEN) {
            throw new BladDomenowy("Przekroczono limit " + LIMIT_WYPOZYCZEN + " wypożyczeń jednocześnie");
        }
        sprzet.oznaczJakoWypozyczony();
        wypozyczoneSprzety.add(sprzet);
    }

    public void zwroc(Sprzet sprzet) {
        if (!wypozyczoneSprzety.remove(sprzet)) {
            throw new BladDomenowy("Klient nie wypożyczył sprzętu '" + sprzet.nazwa() + "'");
        }
        sprzet.oznaczJakoZwrocony();
        zakonczoneWypozyczenia++;
    }

    public int zakonczoneWypozyczenia() {
        return zakonczoneWypozyczenia;
    }
}
