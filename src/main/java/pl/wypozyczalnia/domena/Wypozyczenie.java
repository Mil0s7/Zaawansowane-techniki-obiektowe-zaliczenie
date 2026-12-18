package pl.wypozyczalnia.domena;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Jedno wypożyczenie sprzętu z terminem zwrotu. Wie, ile dni po terminie oddano sprzęt. */
public class Wypozyczenie {

    private final Sprzet sprzet;
    private final LocalDate dataWypozyczenia;
    private final LocalDate terminZwrotu;

    public Wypozyczenie(Sprzet sprzet, LocalDate dataWypozyczenia, LocalDate terminZwrotu) {
        if (terminZwrotu.isBefore(dataWypozyczenia)) {
            throw new BladDomenowy("Niepoprawny termin zwrotu: nie może być wcześniejszy niż data wypożyczenia");
        }
        this.sprzet = sprzet;
        this.dataWypozyczenia = dataWypozyczenia;
        this.terminZwrotu = terminZwrotu;
    }

    /** Cena wynajmu: stawka dzienna razy liczba dni od wypożyczenia do terminu zwrotu (minimum 1 dzień). */
    public Pieniadze cenaWynajmu() {
        long dni = Math.max(1, ChronoUnit.DAYS.between(dataWypozyczenia, terminZwrotu));
        return sprzet.stawkaDzienna().razy((int) dni);
    }

    public Sprzet sprzet() {
        return sprzet;
    }

    public LocalDate terminZwrotu() {
        return terminZwrotu;
    }

    public Pieniadze obliczKare(LocalDate dataZwrotu, PolitykaKar polityka) {
        long dniSpoznienia = Math.max(0, ChronoUnit.DAYS.between(terminZwrotu, dataZwrotu));
        return polityka.oblicz(sprzet.stawkaDzienna(), dniSpoznienia);
    }
}
