package pl.wypozyczalnia.domena;

import java.time.LocalDate;

/** Ogniwo łańcucha: klient z niezwróconym sprzętem po terminie nie może wypożyczać kolejnego. */
public class BrakZaleglosci extends KontrolaWypozyczenia {

    @Override
    protected void sprawdzTaKontrole(Klient klient, Sprzet sprzet, LocalDate dataWypozyczenia) {
        // celowo niedokończone: czerwony test
    }
}
