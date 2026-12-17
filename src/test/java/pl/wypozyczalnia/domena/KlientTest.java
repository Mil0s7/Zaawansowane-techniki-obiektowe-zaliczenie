package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KlientTest {

    private Sprzet sprzet(String id) {
        return new Sprzet(id, "Sprzęt " + id, Pieniadze.zl("10"));
    }

    @Test
    void klientMozeWypozyczycTrzySprzety() {
        Klient klient = new Klient("K1", "Anna");

        assertThatCode(() -> {
            klient.wypozycz(sprzet("S1"));
            klient.wypozycz(sprzet("S2"));
            klient.wypozycz(sprzet("S3"));
        }).doesNotThrowAnyException();
    }

    @Test
    void klientNieMozeWypozyczycCzwartegoSprzetu() {
        Klient klient = new Klient("K1", "Anna");
        klient.wypozycz(sprzet("S1"));
        klient.wypozycz(sprzet("S2"));
        klient.wypozycz(sprzet("S3"));

        assertThatThrownBy(() -> klient.wypozycz(sprzet("S4")))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("limit");
    }
}
