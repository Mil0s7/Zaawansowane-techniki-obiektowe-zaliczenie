package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KaraProcentowaTest {

    private final PolitykaKar kara = new KaraProcentowa(50);

    @Test
    void za_kazdy_dzien_spoznienia_placi_sie_polowe_stawki() {
        Pieniadze wynik = kara.oblicz(Pieniadze.zl("20"), 3);

        assertThat(wynik).isEqualTo(Pieniadze.zl("30"));
    }

    @Test
    void bez_spoznienia_kara_wynosi_zero() {
        assertThat(kara.oblicz(Pieniadze.zl("20"), 0)).isEqualTo(Pieniadze.ZERO);
    }
}
