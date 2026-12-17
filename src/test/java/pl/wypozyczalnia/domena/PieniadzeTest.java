package pl.wypozyczalnia.domena;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PieniadzeTest {

    @Test
    void dodajeKwoty() {
        assertThat(Pieniadze.zl("10.50").dodaj(Pieniadze.zl("2.25"))).isEqualTo(Pieniadze.zl("12.75"));
    }

    @Test
    void mnozyKwotePrzezLiczbeDni() {
        assertThat(Pieniadze.zl("20").razy(3)).isEqualTo(Pieniadze.zl("60"));
    }

    @Test
    void naliczaRabatProcentowy() {
        assertThat(Pieniadze.zl("200").pomniejszOProcent(10)).isEqualTo(Pieniadze.zl("180"));
    }

    @Test
    void odrzucaKwoteUjemna() {
        assertThatThrownBy(() -> Pieniadze.zl("-1")).isInstanceOf(BladDomenowy.class);
    }
}
