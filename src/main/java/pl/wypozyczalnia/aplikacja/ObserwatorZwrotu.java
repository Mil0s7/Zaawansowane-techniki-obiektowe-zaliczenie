package pl.wypozyczalnia.aplikacja;

import pl.wypozyczalnia.domena.Klient;
import pl.wypozyczalnia.domena.Pieniadze;
import pl.wypozyczalnia.domena.Sprzet;

/**
 * Wzorzec Obserwator: serwis ogłasza, że sprzęt wrócił, a obserwatorzy sami decydują, co z tym zrobić
 * (rejestr, log, powiadomienie). Nowa reakcja to nowy obserwator, bez zmiany serwisu.
 */
public interface ObserwatorZwrotu {

    void zwrocono(Klient klient, Sprzet sprzet, Pieniadze kara);
}
