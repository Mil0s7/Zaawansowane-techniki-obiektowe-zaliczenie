package pl.wypozyczalnia.infrastruktura;

import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;

import static org.assertj.core.api.Assertions.assertThat;

class PamieciowoRepozytoriumTest {

    @Test
    void zapisanego_klienta_mozna_znalezc_po_id() {
        Repozytorium<Klient> klienci = new PamieciowoRepozytorium<>();
        Klient anna = new Klient("K1", "Anna");

        klienci.zapisz(anna);

        assertThat(klienci.znajdzPoId("K1")).contains(anna);
    }

    @Test
    void to_samo_repozytorium_dziala_dla_sprzetu() {
        Repozytorium<Sprzet> sprzety = new PamieciowoRepozytorium<>();
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));
        sprzety.zapisz(new Sprzet("S2", "Szlifierka", Pieniadze.zl("15")));

        assertThat(sprzety.wszystkie()).hasSize(2);
    }

    @Test
    void nieistniejace_id_zwraca_pusty_wynik_zamiast_null() {
        Repozytorium<Klient> klienci = new PamieciowoRepozytorium<>();

        assertThat(klienci.znajdzPoId("brak")).isEmpty();
    }
}
