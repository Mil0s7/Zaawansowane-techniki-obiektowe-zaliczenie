package pl.wypozyczalnia.domena;

import java.time.LocalDate;

/** Ogniwo łańcucha: klient z niezwróconym sprzętem po terminie nie może wypożyczać kolejnego. */
public class BrakZaleglosci extends KontrolaWypozyczenia {

    @Override
    protected void sprawdzTaKontrole(Klient klient, Sprzet sprzet, LocalDate dataWypozyczenia) {
        boolean maZaleglosc = klient.aktywneWypozyczenia().stream()
                .anyMatch(w -> w.terminZwrotu().isBefore(dataWypozyczenia));
        if (maZaleglosc) {
            throw new BladDomenowy("Klient ma zaległy zwrot i nie może wypożyczyć kolejnego sprzętu");
        }
    }
}
