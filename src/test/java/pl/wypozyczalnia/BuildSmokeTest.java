package pl.wypozyczalnia;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BuildSmokeTest {

    @Test
    void budowanieITestyDzialaja() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
    }
}
