package pl.wypozyczalnia.domena;

import java.time.LocalDate;

/**
 * Wzorzec Łańcuch zobowiązań: każde ogniwo sprawdza jedną regułę wypożyczenia i przekazuje sprawę dalej.
 * Nową regułę dodajemy jako nowe ogniwo, bez zmiany serwisu i pozostałych ogniw.
 */
public abstract class KontrolaWypozyczenia {

    private KontrolaWypozyczenia nastepna;

    /** Podpina kolejne ogniwo i zwraca je, żeby można było zapisać cały łańcuch w jednej linii. */
    public KontrolaWypozyczenia potem(KontrolaWypozyczenia kolejna) {
        this.nastepna = kolejna;
        return kolejna;
    }

    public final void sprawdz(Klient klient, Sprzet sprzet, LocalDate dataWypozyczenia) {
        sprawdzTaKontrole(klient, sprzet, dataWypozyczenia);
        if (nastepna != null) {
            nastepna.sprawdz(klient, sprzet, dataWypozyczenia);
        }
    }

    /** Rzuca BladDomenowy, gdy reguła tego ogniwa jest złamana. */
    protected abstract void sprawdzTaKontrole(Klient klient, Sprzet sprzet, LocalDate dataWypozyczenia);
}
