package pl.wypozyczalnia.aplikacja;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.wypozyczalnia.domena.BladDomenowy;
import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Repozytorium;
import pl.wypozyczalnia.domena.Sprzet;
import pl.wypozyczalnia.infrastruktura.PamieciowoRepozytorium;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WypozyczalniaSerwisTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);

    private Repozytorium<Klient> klienci;
    private Repozytorium<Sprzet> sprzety;
    private WypozyczalniaSerwis serwis;

    @BeforeEach
    void przygotuj() {
        klienci = new PamieciowoRepozytorium<>();
        sprzety = new PamieciowoRepozytorium<>();
        serwis = new WypozyczalniaSerwis(klienci, sprzety);
        klienci.zapisz(new Klient("K1", "Anna"));
        sprzety.zapisz(new Sprzet("S1", "Wiertarka", Pieniadze.zl("20")));
    }

    @Test
    void klient_wypozycza_dostepny_sprzet() {
        serwis.wypozycz("K1", "S1", START, TERMIN);

        assertThat(sprzety.znajdzPoId("S1").orElseThrow().czyDostepny()).isFalse();
    }

    @Test
    void nie_mozna_wypozyczyc_dla_nieistniejacego_klienta() {
        assertThatThrownBy(() -> serwis.wypozycz("brak", "S1", START, TERMIN))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("klienta");
    }

    @Test
    void nie_mozna_wypozyczyc_nieistniejacego_sprzetu() {
        assertThatThrownBy(() -> serwis.wypozycz("K1", "brak", START, TERMIN))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("sprzętu");
    }
}
