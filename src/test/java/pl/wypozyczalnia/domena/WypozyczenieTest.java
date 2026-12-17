package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class WypozyczenieTest {

    private final Sprzet wiertarka = new Sprzet("S1", "Wiertarka", Pieniadze.zl("20"));
    private final Wypozyczenie wypozyczenie = new Wypozyczenie(wiertarka, LocalDate.of(2026, 12, 10));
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
}
