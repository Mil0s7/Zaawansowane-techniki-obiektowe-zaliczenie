package pl.wypozyczalnia.domena;

/** Wzorzec Strategia: sposób liczenia kary za spóźnienie można podmienić bez zmiany reszty kodu. */
public interface PolitykaKar {

    Pieniadze oblicz(Pieniadze stawkaDzienna, long dniSpoznienia);
}
