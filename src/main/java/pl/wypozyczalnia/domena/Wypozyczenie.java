package pl.wypozyczalnia.domena;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Jedno wypożyczenie sprzętu z terminem zwrotu. Wie, ile dni po terminie oddano sprzęt. */
public class Wypozyczenie {

    private final Sprzet sprzet;
    private final LocalDate terminZwrotu;

    public Wypozyczenie(Sprzet sprzet, LocalDate terminZwrotu) {
        this.sprzet = sprzet;
        this.terminZwrotu = terminZwrotu;
    }

    public Sprzet sprzet() {
        return sprzet;
    }

    public Pieniadze obliczKare(LocalDate dataZwrotu, PolitykaKar polityka) {
        long dniSpoznienia = Math.max(0, ChronoUnit.DAYS.between(terminZwrotu, dataZwrotu));
        return polityka.oblicz(sprzet.stawkaDzienna(), dniSpoznienia);
    }
}
