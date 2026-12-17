package pl.wypozyczalnia.domena;

/** Wzorzec Strategia: sposób przyznawania rabatu klientowi można podmienić. */
public interface PolitykaRabatu {

    Pieniadze zastosuj(Pieniadze cena, Klient klient);
}
