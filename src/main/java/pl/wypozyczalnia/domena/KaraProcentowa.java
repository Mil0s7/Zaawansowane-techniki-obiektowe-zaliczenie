package pl.wypozyczalnia.domena;

/** Domyślna kara: ustalony procent dziennej stawki za każdy dzień spóźnienia. */
public class KaraProcentowa implements PolitykaKar {

    private final int procent;

    public KaraProcentowa(int procent) {
        this.procent = procent;
    }

    @Override
    public Pieniadze oblicz(Pieniadze stawkaDzienna, long dniSpoznienia) {
        return stawkaDzienna.pomniejszOProcent(100 - procent).razy((int) dniSpoznienia);
    }
}
