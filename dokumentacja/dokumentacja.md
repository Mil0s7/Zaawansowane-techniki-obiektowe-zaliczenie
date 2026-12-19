# Wypożyczalnia sprzętu: dokumentacja projektu

**Imię i nazwisko:** Miłosz Tokarski  
**Numer albumu:** 68497  
**Przedmiot:** Zaawansowane techniki obiektowe  
**Repozytorium:** https://github.com/Mil0s7/Zaawansowane-techniki-obiektowe-zaliczenie

---

## 1. Opis domeny

Aplikacja konsolowa (Java 21, Maven) obsługuje wypożyczalnię sprzętu. Klienci wypożyczają sprzęt na określony czas, a przy zwrocie aplikacja liczy kwotę do zapłaty: cenę wynajmu (z rabatem dla stałych klientów) plus karę za spóźnienie. Dane są przechowywane w pamięci.

### Przypadki użycia i reguły biznesowe

| Przypadek użycia | Reguły biznesowe |
|---|---|
| **Wypożycz sprzęt** | klient ma co najwyżej 3 wypożyczone sprzęty naraz; sprzętu nie można wypożyczyć dwa razy; termin zwrotu nie może być wcześniejszy niż data wypożyczenia; klient z zaległym zwrotem nie wypożyczy kolejnego sprzętu |
| **Zwróć sprzęt** | cena wynajmu to stawka dzienna razy liczba dni (minimum 1); stały klient (min. 5 zakończonych wypożyczeń) ma 10% rabatu na cenę wynajmu; kara za spóźnienie to 50% stawki dziennej za każdy dzień spóźnienia i rabat jej nie obejmuje; nie można zwrócić sprzętu, którego klient nie wypożyczył |
| **Pokaż wypożyczenia klienta** | lista tylko aktywnych wypożyczeń; nieistniejący klient to błąd |
| Dodaj klienta / sprzęt (pomocnicze) | id nadaje aplikacja; klient musi mieć imię, sprzęt nazwę, kwoty nie mogą być ujemne |

### Słownik pojęć domenowych

| Pojęcie | Znaczenie |
|---|---|
| Klient | osoba wypożyczająca sprzęt, ma id, imię i listę aktywnych wypożyczeń |
| Sprzęt | pojedynczy egzemplarz do wypożyczenia, ma nazwę i stawkę dzienną |
| Wypożyczenie | sprzęt wypożyczony klientowi od daty do terminu zwrotu |
| Stawka dzienna | cena wypożyczenia sprzętu za jeden dzień |
| Termin zwrotu | ostatni dzień, w którym sprzęt należy oddać bez kary |
| Kara | dopłata za każdy dzień spóźnienia ze zwrotem |
| Rabat | zniżka procentowa na cenę wynajmu dla stałego klienta |
| Stały klient | klient z co najmniej 5 zakończonymi wypożyczeniami |
| Zaległość | niezwrócony sprzęt po terminie zwrotu |

### Scenariusze BDD

Testy w `src/test/java/pl/wypozyczalnia/bdd/ScenariuszeBddTest.java` mają tę samą strukturę (given, when, then, oznaczone komentarzami).

**Scenariusz 1: limit wypożyczeń**

- *Zakładając,* że klient Anna ma już wypożyczone trzy sprzęty,
- *Gdy* próbuje wypożyczyć czwarty,
- *Wtedy* wypożyczenie zostaje odrzucone z informacją o limicie, a czwarty sprzęt nadal jest dostępny.

**Scenariusz 2: rabat nie obejmuje kary**

- *Zakładając,* że Piotr zakończył 5 wypożyczeń i wypożyczył wiertarkę (20 zł dziennie) na 3 dni,
- *Gdy* oddaje ją dwa dni po terminie,
- *Wtedy* płaci 74 zł: 54 zł za wynajem (60 zł minus 10%) plus 20 zł kary bez rabatu.

**Scenariusz 3: zaległy zwrot blokuje wypożyczenie**

- *Zakładając,* że Marek wypożyczył wiertarkę z terminem zwrotu 10.12 i jej nie oddał,
- *Gdy* 12.12 próbuje wypożyczyć szlifierkę,
- *Wtedy* wypożyczenie zostaje odrzucone z informacją o zaległości, a po oddaniu wiertarki może wypożyczyć szlifierkę.

---

## 2. Struktura projektu

![Struktura pakietów](zrzuty/struktura.png)

| Pakiet (`pl.wypozyczalnia`) | Warstwa | Zawartość |
|---|---|---|
| `domena` | domena (nie zależy od innych warstw) | encje `Encja`, `Klient`, `Sprzet`, `Wypozyczenie`; obiekt wartości `Pieniadze`; reguły; strategie `PolitykaKar`, `PolitykaRabatu`; łańcuch `KontrolaWypozyczenia`; `FabrykaEncji`; interfejs `Repozytorium<T>` |
| `aplikacja` | aplikacja | `WypozyczalniaSerwis` (przypadki użycia), `ObserwatorZwrotu`, `RejestrSpoznien` |
| `infrastruktura` | infrastruktura | `PamieciowoRepozytorium<T>` |
| `konsola` | interfejs użytkownika | `Konsola` (menu, walidacja wejścia) |
| (główny) | | `Main` łączy obiekty ręcznie, bez frameworków i kontenerów DI |

---

## 3. Tabela realizacji wymagań

| Wymaganie | Klasa lub plik | Commit | Uzasadnienie |
|---|---|---|---|
| Encje (DDD) | `Encja`, `Sprzet`, `Klient` | 913be8d, 991bfce | tożsamość po `id`, `equals` porównuje po id |
| Obiekt wartości (record) | `Pieniadze` | 11aaf62 | niemutowalny, walidacja kwoty, dokładne liczenie w `BigDecimal` |
| Agregat pilnujący reguł | `Klient` (korzeń) | 991bfce, ff001f1 | limit 3 i lista wypożyczeń prywatna, zmiana tylko przez `wypozycz`/`zwroc` |
| Repozytorium: interfejs w domenie, implementacja w infrastrukturze | `Repozytorium`, `PamieciowoRepozytorium` | 78a5a1b, bd6f9f1 | domena nie wie, jak dane są przechowywane |
| Generyki z ograniczeniem typu | `Repozytorium<T extends Encja>` | 78a5a1b, ffc83a2 | użyte z `Klient` i `Sprzet` |
| Hermetyzacja, `Optional`, własny wyjątek | `BladDomenowy`, `znajdzPoId`, `List.copyOf` | 11aaf62, bd6f9f1, 762bb88 | brak `null`, kopie obronne kolekcji |
| TDD: czerwony i zielony | limit 3 | 37813c6 → 991bfce | test przed kodem |
| TDD (kolejne pary) | kara, rabat, repozytorium, serwis, termin zwrotu, zwrot, lista, łańcuch, fabryka, obserwator | 2c1a577 → 115fc86, 532ed77 → b0ce3d6, ffc83a2 → bd6f9f1, c94ee69 → 7f6f2e9, 2c371e5 → ff001f1, ee8df7b → cc8ae29, 3ef694a → 762bb88, aa5e178 → 9fcc2ef, 6512e50 → 57e0187, 24f27a5 → 6745d6c | każda reguła z testem poprawnym i blokującym |
| BDD (3 scenariusze) | `ScenariuszeBddTest` | 3b66ba5, 4a088bd, fe0c10a | given/when/then przez warstwę aplikacji |
| Wzorzec Strategia | `PolitykaKar`, `KaraProcentowa`, `PolitykaRabatu`, `RabatDlaStalegoKlienta` | 2c1a577, 115fc86, 532ed77, b0ce3d6 | zasady kary i rabatu mogą się zmieniać bez edycji serwisu |
| Wzorzec Łańcuch zobowiązań | `KontrolaWypozyczenia`, `BrakZaleglosci` | aa5e178, 9fcc2ef, a121dd1 | niezależne kontrole przy wypożyczeniu; nową regułę dopisujemy jako ogniwo |
| Wzorzec Fabryka | `FabrykaEncji` | 6512e50, 57e0187 | jedyne miejsce nadające unikalne id, brak duplikatów |
| Wzorzec Obserwator | `ObserwatorZwrotu`, `RejestrSpoznien` | 24f27a5, 6745d6c, 79e6e89 | nowa reakcja na zwrot to nowy obserwator, bez edycji serwisu |
| Warstwy i ręczne łączenie obiektów | `Main`, `WypozyczalniaSerwis` | 9483c09 | brak frameworków i kontenerów DI |
| Walidacja danych wejściowych | `Konsola` | d6ed54b, 9483c09, f447825 | błędne dane to komunikat, a nie awaria |
| README | `README.md` | 9c7a620, 5daf6a7 | zbudowanie, uruchomienie, testy |
| Refaktoryzacje | `Konsola`, `Klient`/`Wypozyczenie` | patrz rozdział 5 | trzy prawdziwe smelle, które pojawiły się w trakcie pracy |

### Zasady SOLID

| Zasada | Gdzie w kodzie | Uzasadnienie |
|---|---|---|
| **S** (jedna odpowiedzialność) | `Wypozyczenie` liczy cenę i karę, `KaraProcentowa` tylko karę, `Konsola` tylko rozmowę z użytkownikiem, `WypozyczalniaSerwis` tylko kolejność kroków | każda klasa ma jeden powód do zmiany |
| **O** (otwarte/zamknięte) | nowa kara, rabat albo ogniwo łańcucha to nowa klasa | serwis i istniejące klasy zostają bez zmian |
| **L** (podstawialność Liskov) | każda `PolitykaKar`, `PolitykaRabatu`, `KontrolaWypozyczenia`, `Repozytorium<T>` może zastąpić inną | testy serwisu działają z każdą implementacją |
| **I** (małe interfejsy) | `PolitykaKar` i `PolitykaRabatu` (1 metoda), `ObserwatorZwrotu` (1), `Repozytorium` (3) | klasa implementuje tylko to, czego potrzebuje |
| **D** (odwrócenie zależności) | serwis zależy od interfejsów (`Repozytorium`, `PolitykaKar`, `PolitykaRabatu`, `KontrolaWypozyczenia`), `Main` wstrzykuje implementacje ręcznie | zamiana implementacji bez zmiany serwisu |

---

## 4. Zrzuty ekranu

**Wynik testów (wszystkie zielone, w tym scenariusze BDD):**

![Testy](zrzuty/testy.png)

**Przebieg przypadków użycia w aplikacji, w tym reakcja na błędne dane:**

Wypożyczenie i zwrot z karą (do zapłaty 80,00 zł):

![Aplikacja: wypożyczenie i zwrot](zrzuty/aplikacja.png)

Reakcja na błędne dane (nieistniejący klient, komunikat zamiast awarii):

![Aplikacja: błędne dane](zrzuty/aplikacja_blad.png)

**Historia commitów:**

Wynik polecenia `git log --oneline` (najnowsze commity na górze):

{{GITLOG}}

---

## 5. Refaktoryzacje

**1. Duplikacja obsługi błędów w konsoli** (Extract Method). Trzy metody (`wypozycz`, `zwroc`, `pokazWypozyczenia`) miały taki sam blok `try/catch`. Wydzielone do `obsluzBledy(Runnable)`. Przed: `d0f709f`, po: `aaad410`.

```java
// przed (powtórzone w trzech metodach)
try { ... } catch (BladDomenowy | DateTimeParseException | IllegalArgumentException e) {
    wyjscie.println("Błąd: " + komunikat(e));
}
// po
private void wypozycz() { obsluzBledy(() -> { ... }); }
```

**2. Długi łańcuch `if` w pętli menu** (zastąpienie instrukcji warunkowych przez `switch`). Sześć niemal identycznych bloków `if (wybor.equals("N")) { akcja(); continue; }`. Przed: `5daf6a7`, po: commit „Refaktoryzacja: zastąp łańcuch if w menu konsoli instrukcją switch".

```java
// przed
if (wybor.equals("1")) { wypozycz(); continue; }
if (wybor.equals("2")) { zwroc(); continue; }   // ... i tak sześć razy
// po
switch (wybor) { case "1" -> wypozycz(); case "2" -> zwroc(); /* ... */ default -> ...; }
```

**3. Źle ulokowana odpowiedzialność za karę** (Move Method). Najpierw `Klient.zwroc` liczył karę (`5340d77`), ale serwis potrzebował całego wypożyczenia (cena, rabat i kara osobno). `Klient.zwroc` zwraca teraz zakończone `Wypozyczenie`, a kwotę liczy serwis. Przed: `5340d77`, po: `0da9cb5`.

---

## 6. Deklaracja użycia narzędzi AI

Korzystałem z narzędzia Claude Code (Anthropic). Narzędzie napisało większość kodu w małych krokach (test, implementacja, refaktoryzacja), a ja zatwierdzałem każdy krok, podejmowałem decyzje o regułach biznesowych (np. rabat nie obejmuje kary) i odpowiadałem na pytania kontrolne w osobnych notatkach. Rozumiem działanie kodu, ale zaznaczam, że większość kodu została napisana przez narzędzie.
