package pl.wypozyczalnia.domena;

/** Encja: egzemplarz sprzętu do wypożyczenia. Sam pilnuje, żeby nie wypożyczyć go dwa razy. */
public class Sprzet extends Encja {

    private final String nazwa;
    private final Pieniadze stawkaDzienna;
    private boolean wypozyczony;

    public Sprzet(String id, String nazwa, Pieniadze stawkaDzienna) {
        super(id);
        if (nazwa == null || nazwa.isBlank()) {
            throw new BladDomenowy("Nazwa sprzętu nie może być pusta");
        }
        this.nazwa = nazwa;
        this.stawkaDzienna = stawkaDzienna;
    }

    public String nazwa() {
        return nazwa;
    }

    public Pieniadze stawkaDzienna() {
        return stawkaDzienna;
    }

    public boolean czyDostepny() {
        return !wypozyczony;
    }

    public void oznaczJakoWypozyczony() {
        if (wypozyczony) {
            throw new BladDomenowy("Sprzęt '" + nazwa + "' jest już wypożyczony");
        }
        wypozyczony = true;
    }

    public void oznaczJakoZwrocony() {
        wypozyczony = false;
    }
}
