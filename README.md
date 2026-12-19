# Wypożyczalnia sprzętu

Projekt zaliczeniowy z przedmiotu Zaawansowane techniki obiektowe. Aplikacja konsolowa w Javie do wypożyczania sprzętu z regułami biznesowymi (limity, kary, rabaty).

## Wymagania

- Java 21
- Maven 3.9+

## Budowanie i testy

```
mvn clean package
mvn test
```

## Uruchomienie

```
mvn compile
java -cp target/classes pl.wypozyczalnia.Main
```

Po starcie pojawia się menu: 1 wypożycz sprzęt, 2 zwróć sprzęt, 3 pokaż wypożyczenia klienta, 4 dodaj klienta, 5 dodaj sprzęt, 6 pokaż spóźnione zwroty, 0 wyjście. Daty wpisuje się w formacie `RRRR-MM-DD`, stawkę dzienną w złotych (np. `12.50`). Id nowych klientów i sprzętu (K3, S4, ...) nadaje aplikacja.

Aplikacja startuje z przykładowymi danymi (dane są tylko w pamięci i znikają po zamknięciu programu):

| Klienci | Sprzęt (stawka dzienna) |
|---|---|
| `K1` Anna, `K2` Piotr | `S1` Wiertarka (20 zł), `S2` Szlifierka (15 zł), `S3` Drabina (10 zł) |

Przykład: wybierz `1`, podaj `K1`, `S1`, `2026-12-07`, `2026-12-10`. Potem `2`, `K1`, `S1`, `2026-12-12`: do zapłaty 80 zł (3 dni po 20 zł plus kara za 2 dni spóźnienia).

## Reguły biznesowe

- Klient może mieć naraz co najwyżej 3 wypożyczone sprzęty.
- Sprzętu nie można wypożyczyć, gdy jest już wypożyczony.
- Termin zwrotu nie może być wcześniejszy niż data wypożyczenia.
- Kara za spóźnienie: 50% dziennej stawki za każdy dzień spóźnienia (bez rabatu).
- Rabat 10% na cenę wynajmu dla stałego klienta (co najmniej 5 zakończonych wypożyczeń).
- Klient z niezwróconym sprzętem po terminie nie może wypożyczyć kolejnego.
- Klient musi mieć imię, sprzęt nazwę, a kwoty nie mogą być ujemne.

## Architektura

Pakiety w `pl.wypozyczalnia`: `domena` (encje, obiekty wartości, reguły, interfejs repozytorium), `aplikacja` (serwis z przypadkami użycia), `infrastruktura` (repozytorium w pamięci), `konsola` (interfejs użytkownika). Obiekty łączone ręcznie w `Main`, bez frameworków.
