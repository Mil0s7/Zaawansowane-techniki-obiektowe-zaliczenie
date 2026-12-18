package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KlientTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 7);
    private static final LocalDate TERMIN = LocalDate.of(2026, 12, 10);
    private static final PolitykaKar KARA = new KaraProcentowa(50);

    private Sprzet sprzet(String id) {
        return new Sprzet(id, "Sprzęt " + id, Pieniadze.zl("10"));
    }

    @Test
    void klientMozeWypozyczycTrzySprzety() {
        Klient klient = new Klient("K1", "Anna");

        assertThatCode(() -> {
            klient.wypozycz(sprzet("S1"), START, TERMIN);
            klient.wypozycz(sprzet("S2"), START, TERMIN);
            klient.wypozycz(sprzet("S3"), START, TERMIN);
        }).doesNotThrowAnyException();
    }

    @Test
    void klientNieMozeWypozyczycCzwartegoSprzetu() {
        Klient klient = new Klient("K1", "Anna");
        klient.wypozycz(sprzet("S1"), START, TERMIN);
        klient.wypozycz(sprzet("S2"), START, TERMIN);
        klient.wypozycz(sprzet("S3"), START, TERMIN);

        assertThatThrownBy(() -> klient.wypozycz(sprzet("S4"), START, TERMIN))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("limit");
    }

    @Test
    void zwrot_zwalnia_sprzet_i_liczy_zakonczone_wypozyczenie() {
        Klient klient = new Klient("K1", "Anna");
        Sprzet s1 = sprzet("S1");
        klient.wypozycz(s1, START, TERMIN);

        klient.zwroc(s1, TERMIN, KARA);

        assertThat(s1.czyDostepny()).isTrue();
        assertThat(klient.zakonczoneWypozyczenia()).isEqualTo(1);
    }

    @Test
    void nie_mozna_zwrocic_sprzetu_ktorego_klient_nie_wypozyczyl() {
        Klient klient = new Klient("K1", "Anna");

        assertThatThrownBy(() -> klient.zwroc(sprzet("S1"), TERMIN, KARA)).isInstanceOf(BladDomenowy.class);
    }

    @Test
    void zwrot_po_terminie_zwraca_kare_a_w_terminie_zero() {
        Klient klient = new Klient("K1", "Anna");
        Sprzet s1 = sprzet("S1");
        Sprzet s2 = sprzet("S2");
        klient.wypozycz(s1, START, TERMIN);
        klient.wypozycz(s2, START, TERMIN);

        Pieniadze spozniony = klient.zwroc(s1, TERMIN.plusDays(2), KARA);
        Pieniadze wTerminie = klient.zwroc(s2, TERMIN, KARA);

        assertThat(spozniony).isEqualTo(Pieniadze.zl("10"));
        assertThat(wTerminie).isEqualTo(Pieniadze.ZERO);
    }
}
