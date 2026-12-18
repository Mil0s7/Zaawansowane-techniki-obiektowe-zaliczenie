package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WypozyczenieTest {

    private final Sprzet wiertarka = new Sprzet("S1", "Wiertarka", Pieniadze.zl("20"));
    private final Wypozyczenie wypozyczenie = new Wypozyczenie(wiertarka, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 10));
    private final PolitykaKar kara = new KaraProcentowa(50);

    @Test
    void zwrot_dwa_dni_po_terminie_kosztuje_kare_za_dwa_dni() {
        Pieniadze wynik = wypozyczenie.obliczKare(LocalDate.of(2026, 12, 12), kara);

        assertThat(wynik).isEqualTo(Pieniadze.zl("20"));
    }

    @Test
    void zwrot_w_terminie_nie_kosztuje_kary() {
        assertThat(wypozyczenie.obliczKare(LocalDate.of(2026, 12, 10), kara)).isEqualTo(Pieniadze.ZERO);
    }

    @Test
    void zwrot_przed_terminem_nie_kosztuje_kary() {
        assertThat(wypozyczenie.obliczKare(LocalDate.of(2026, 12, 8), kara)).isEqualTo(Pieniadze.ZERO);
    }

    @Test
    void cena_wynajmu_to_stawka_razy_liczba_dni() {
        Wypozyczenie trzyDni = new Wypozyczenie(wiertarka, LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 10));

        assertThat(trzyDni.cenaWynajmu()).isEqualTo(Pieniadze.zl("60"));
    }

    @Test
    void wypozyczenie_na_jeden_dzien_kosztuje_jedna_stawke() {
        Wypozyczenie tegoSamegoDnia = new Wypozyczenie(wiertarka, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10));

        assertThat(tegoSamegoDnia.cenaWynajmu()).isEqualTo(Pieniadze.zl("20"));
    }

    @Test
    void termin_zwrotu_nie_moze_byc_wczesniejszy_niz_data_wypozyczenia() {
        assertThatThrownBy(() -> new Wypozyczenie(wiertarka, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 9)))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("termin");
    }
}
