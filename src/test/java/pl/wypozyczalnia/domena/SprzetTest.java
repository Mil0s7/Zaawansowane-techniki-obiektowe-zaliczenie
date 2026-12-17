package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SprzetTest {

    private Sprzet wiertarka() {
        return new Sprzet("S1", "Wiertarka", Pieniadze.zl("20"));
    }

    @Test
    void nowySprzetJestDostepny() {
        assertThat(wiertarka().czyDostepny()).isTrue();
    }

    @Test
    void wypozyczonySprzetNieJestDostepny() {
        Sprzet sprzet = wiertarka();
        sprzet.oznaczJakoWypozyczony();
        assertThat(sprzet.czyDostepny()).isFalse();
    }

    @Test
    void nieMoznaWypozyczycTegoSamegoSprzetuDwaRazy() {
        Sprzet sprzet = wiertarka();
        sprzet.oznaczJakoWypozyczony();
        assertThatThrownBy(sprzet::oznaczJakoWypozyczony).isInstanceOf(BladDomenowy.class);
    }

    @Test
    void zwroconySprzetJestZnowuDostepny() {
        Sprzet sprzet = wiertarka();
        sprzet.oznaczJakoWypozyczony();
        sprzet.oznaczJakoZwrocony();
        assertThat(sprzet.czyDostepny()).isTrue();
    }

    @Test
    void odrzucaPustaNazwe() {
        assertThatThrownBy(() -> new Sprzet("S1", " ", Pieniadze.zl("20"))).isInstanceOf(BladDomenowy.class);
    }

    @Test
    void sprzetyZTymSamymIdSaRowne() {
        assertThat(wiertarka()).isEqualTo(new Sprzet("S1", "Inna nazwa", Pieniadze.zl("5")));
    }
}
