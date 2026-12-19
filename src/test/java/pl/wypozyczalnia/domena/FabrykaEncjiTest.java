package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FabrykaEncjiTest {

    private final FabrykaEncji fabryka = new FabrykaEncji();

    @Test
    void kolejni_klienci_dostaja_unikalne_id() {
        Klient pierwszy = fabryka.nowyKlient("Anna");
        Klient drugi = fabryka.nowyKlient("Piotr");

        assertThat(pierwszy.id()).isEqualTo("K1");
        assertThat(drugi.id()).isEqualTo("K2");
        assertThat(drugi.imie()).isEqualTo("Piotr");
    }

    @Test
    void kolejny_sprzet_dostaje_unikalne_id_niezaleznie_od_klientow() {
        fabryka.nowyKlient("Anna");

        Sprzet wiertarka = fabryka.nowySprzet("Wiertarka", Pieniadze.zl("20"));
        Sprzet drabina = fabryka.nowySprzet("Drabina", Pieniadze.zl("10"));

        assertThat(wiertarka.id()).isEqualTo("S1");
        assertThat(drabina.id()).isEqualTo("S2");
    }

    @Test
    void klient_bez_imienia_jest_odrzucany() {
        assertThatThrownBy(() -> fabryka.nowyKlient("  "))
                .isInstanceOf(BladDomenowy.class)
                .hasMessageContaining("Imię");
    }
}
