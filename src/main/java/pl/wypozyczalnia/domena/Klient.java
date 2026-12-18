package pl.wypozyczalnia.domena;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Encja i korzeń agregatu: klient wypożyczalni. */
public class Klient extends Encja {

    private static final int LIMIT_WYPOZYCZEN = 3;

    private final String imie;
    private final List<Wypozyczenie> wypozyczenia = new ArrayList<>();
    private int zakonczoneWypozyczenia;

    public Klient(String id, String imie) {
        super(id);
        this.imie = imie;
    }

    public String imie() {
        return imie;
    }

    public void wypozycz(Sprzet sprzet, LocalDate dataWypozyczenia, LocalDate terminZwrotu) {
        if (wypozyczenia.size() >= LIMIT_WYPOZYCZEN) {
            throw new BladDomenowy("Przekroczono limit " + LIMIT_WYPOZYCZEN + " wypożyczeń jednocześnie");
        }
        sprzet.oznaczJakoWypozyczony();
        wypozyczenia.add(new Wypozyczenie(sprzet, dataWypozyczenia, terminZwrotu));
    }

    /** Zwraca sprzęt i podaje karę za ewentualne spóźnienie (zero, gdy zwrot w terminie). */
    public Pieniadze zwroc(Sprzet sprzet, LocalDate dataZwrotu, PolitykaKar politykaKar) {
        Wypozyczenie wypozyczenie = wypozyczenia.stream()
                .filter(w -> w.sprzet().equals(sprzet))
                .findFirst()
                .orElseThrow(() -> new BladDomenowy("Klient nie wypożyczył sprzętu '" + sprzet.nazwa() + "'"));
        wypozyczenia.remove(wypozyczenie);
        sprzet.oznaczJakoZwrocony();
        zakonczoneWypozyczenia++;
        return wypozyczenie.obliczKare(dataZwrotu, politykaKar);
    }

    public int zakonczoneWypozyczenia() {
        return zakonczoneWypozyczenia;
    }
}
