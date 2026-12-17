package pl.wypozyczalnia.domena;

/** Rabat procentowy dla klienta, który ma co najmniej tyle zakończonych wypożyczeń, ile wynosi próg. */
public class RabatDlaStalegoKlienta implements PolitykaRabatu {

    private final int procent;
    private final int prog;

    public RabatDlaStalegoKlienta(int procent, int prog) {
        this.procent = procent;
        this.prog = prog;
    }

    @Override
    public Pieniadze zastosuj(Pieniadze cena, Klient klient) {
        if (klient.zakonczoneWypozyczenia() >= prog) {
            return cena.pomniejszOProcent(procent);
        }
        return cena;
    }
}
