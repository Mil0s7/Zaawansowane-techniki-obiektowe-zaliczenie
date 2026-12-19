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
        if (imie == null || imie.isBlank()) {
            throw new BladDomenowy("Imię klienta nie może być puste");
        }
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

    /** Zwraca sprzęt i oddaje zakończone wypożyczenie (z niego liczymy cenę i karę). */
    public Wypozyczenie zwroc(Sprzet sprzet) {
        Wypozyczenie wypozyczenie = wypozyczenia.stream()
                .filter(w -> w.sprzet().equals(sprzet))
                .findFirst()
                .orElseThrow(() -> new BladDomenowy("Klient nie wypożyczył sprzętu '" + sprzet.nazwa() + "'"));
        wypozyczenia.remove(wypozyczenie);
        sprzet.oznaczJakoZwrocony();
        zakonczoneWypozyczenia++;
        return wypozyczenie;
    }

    /** Aktywne wypożyczenia: kopia tylko do odczytu, żeby nikt nie zmienił listy z zewnątrz. */
    public List<Wypozyczenie> aktywneWypozyczenia() {
        return List.copyOf(wypozyczenia);
    }

    public int zakonczoneWypozyczenia() {
        return zakonczoneWypozyczenia;
    }
}
