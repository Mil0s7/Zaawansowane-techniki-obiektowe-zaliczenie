package pl.wypozyczalnia.domena;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Jedno wypożyczenie sprzętu z terminem zwrotu. Wie, ile dni po terminie oddano sprzęt. */
public class Wypozyczenie {

    private final Sprzet sprzet;
    private final LocalDate dataWypozyczenia;
    private final LocalDate terminZwrotu;

    public Wypozyczenie(Sprzet sprzet, LocalDate dataWypozyczenia, LocalDate terminZwrotu) {
        this.sprzet = sprzet;
        this.dataWypozyczenia = dataWypozyczenia;
        this.terminZwrotu = terminZwrotu;
    }

    // ponytail: tymczasowy konstruktor bez daty początku, znika w następnym kroku (Klient podaje obie daty)
    public Wypozyczenie(Sprzet sprzet, LocalDate terminZwrotu) {
        this(sprzet, null, terminZwrotu);
    }

    /** Cena wynajmu: stawka dzienna razy liczba dni od wypożyczenia do terminu zwrotu (minimum 1 dzień). */
    public Pieniadze cenaWynajmu() {
        long dni = Math.max(1, ChronoUnit.DAYS.between(dataWypozyczenia, terminZwrotu));
        return sprzet.stawkaDzienna().razy((int) dni);
    }

    public Sprzet sprzet() {
        return sprzet;
    }

    public Pieniadze obliczKare(LocalDate dataZwrotu, PolitykaKar polityka) {
        long dniSpoznienia = Math.max(0, ChronoUnit.DAYS.between(terminZwrotu, dataZwrotu));
        return polityka.oblicz(sprzet.stawkaDzienna(), dniSpoznienia);
    }
}
