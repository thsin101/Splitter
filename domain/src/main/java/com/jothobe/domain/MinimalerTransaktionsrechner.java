package com.jothobe.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.javamoney.moneta.Money;

public class MinimalerTransaktionsrechner {

  public static List<Transaktion> berechneTransaktionen(List<Ausgabe> ausgaben,
                                                        List<Person> mitglieder) {
    final Map<Person, Money> saldoDerPersonen = new HashMap<>();
    setzteNeutralesSaldo(mitglieder, saldoDerPersonen);

    fuelleSaldoNachAusgaben(ausgaben, saldoDerPersonen);

    final List<Person> sortierePersonNachSaldo =
        sortierePersonNachSaldo(saldoDerPersonen, mitglieder);
    final List<Person> kreditoren =
        bestimmeKreditoren(saldoDerPersonen, sortierePersonNachSaldo);
    final List<Person> debitoren =
        bestimmeDebitoren(saldoDerPersonen, sortierePersonNachSaldo);

    return bestimmeTransaktionen(saldoDerPersonen, kreditoren, debitoren);
  }

  /**
   * Bestimmt die minimale Anzahl an Transaktionen, um alle Saldi auszugleichen.
   *
   * @param saldoDerPersonen Zuordnung der Saldos zu Personen
   * @param kreditoren       Eine sortierte Liste aus Personen, die noch Geld bekommen
   * @param debitoren        Eine sortierte Liste aus Personen, die noch Geld schulden
   * @return Liste mit minimalen Transaktionen
   */
  private static List<Transaktion> bestimmeTransaktionen(Map<Person, Money> saldoDerPersonen,
                                                         List<Person> kreditoren,
                                                         List<Person> debitoren) {
    List<Transaktion> transaktionen = new ArrayList<>();
    for (Person kreditor : kreditoren) {

      while (!debitoren.isEmpty()) {

        Money saldoKreditor = saldoDerPersonen.get(kreditor);
        Person debitor = debitoren.get(0);

        Money schuldenDebitor = saldoDerPersonen.get(debitor).abs();

        if (schuldenDebitor.isLessThan(saldoKreditor)) {
          transaktionen.add(new Transaktion(debitor.name(), kreditor.name(), schuldenDebitor));
          Money neuerSaldo = saldoKreditor.subtract(schuldenDebitor);

          saldoDerPersonen.put(kreditor, neuerSaldo);
          debitoren.remove(debitor);
        } else if (schuldenDebitor.isEqualTo(saldoKreditor)) {
          transaktionen.add(new Transaktion(debitor.name(), kreditor.name(), schuldenDebitor));
          Money neuerSaldo = saldoKreditor.subtract(schuldenDebitor);

          saldoDerPersonen.put(kreditor, neuerSaldo);
          debitoren.remove(debitor);
          break;
        } else {
          Money restSchuldenDebitor = schuldenDebitor.subtract(saldoKreditor);
          saldoDerPersonen.put(debitor, restSchuldenDebitor);
          transaktionen.add(new Transaktion(debitor.name(), kreditor.name(), saldoKreditor));

          Money neuerSaldo = saldoKreditor.subtract(schuldenDebitor);
          saldoDerPersonen.put(kreditor, neuerSaldo);
          break;
        }
      }

    }
    return transaktionen;
  }

  /**
   * Fuellt Saldozuordnung mit der Person und Neutralem Saldo.
   *
   * @param mitglieder       Liste aller GruppenMitglieder
   * @param saldoDerPersonen Zuordnung der Saldos zu Personen
   */
  private static void setzteNeutralesSaldo(List<Person> mitglieder,
                                           Map<Person, Money> saldoDerPersonen) {
    mitglieder.forEach(mitglied -> saldoDerPersonen.put(mitglied,
        Money.of(0, "EUR")));
  }

  /**
   * Bestimmt alle Personen, die Geld schulden.
   *
   * @param saldoDerPersonen        Zuordnung der Saldos zu Personen
   * @param sortierePersonNachSaldo Personen, sortiert nach ihrem Saldo
   * @return Eine sortierte Liste aus Personen, die noch Geld schulden
   */
  private static List<Person> bestimmeDebitoren(Map<Person, Money> saldoDerPersonen,
                                                List<Person> sortierePersonNachSaldo) {
    return sortierePersonNachSaldo.stream()
        .filter(person -> saldoDerPersonen.get(person)
            .isLessThan(Money.of(0, "EUR")))
        .collect(Collectors.toList());
  }

  /**
   * Bestimmt alle Personen, die noch Geld bekommen.
   *
   * @param saldoDerPersonen        Zuordnung der Saldos zu Personen
   * @param sortierePersonNachSaldo Personen, sortiert nach ihrem Saldo
   * @return Eine sortierte Liste aus Personen, die noch Geld bekommen
   */
  private static List<Person> bestimmeKreditoren(Map<Person, Money> saldoDerPersonen,
                                                 List<Person> sortierePersonNachSaldo) {
    return sortierePersonNachSaldo.stream()
        .filter(person -> saldoDerPersonen.get(person)
            .isGreaterThan(Money.of(0, "EUR")))
        .collect(Collectors.toList());
  }

  /**
   * Sortiert die Liste an Personen absteigend nach ihrem Saldo.
   *
   * @param saldoDerPersonen Map, die jeder Person ihr Saldo zuordnet
   * @param mitglieder       Mitglieder der Gruppe
   * @return absteigend sortierte Liste nach Saldo
   */
  private static List<Person> sortierePersonNachSaldo(Map<Person, Money> saldoDerPersonen,
                                                      List<Person> mitglieder) {
    return mitglieder.stream()
        .sorted((o1, o2) -> {
          if (saldoDerPersonen.get(o2).isGreaterThan(saldoDerPersonen.get(o1))) {
            return 1;
          }
          return -1;
        })
        .collect(Collectors.toList());
  }

  /**
   * Fuellt das Saldo anhand der Ausgaben fuer jede Person.
   *
   * @param ausgaben         alle Ausgaben der Gruppe
   * @param saldoDerPersonen Map, die jeder Person ihr Saldo zuordnet
   */
  private static void fuelleSaldoNachAusgaben(List<Ausgabe> ausgaben,
                                              Map<Person, Money> saldoDerPersonen) {
    for (Ausgabe ausgabe : ausgaben) {
      Money saldoDesZahlers = saldoDerPersonen.get(ausgabe.zahler());
      saldoDerPersonen.put(ausgabe.zahler(), saldoDesZahlers.add(ausgabe.betrag()));

      List<Person> empfaenger = ausgabe.empfaenger();
      Money anteilProPerson = ausgabe.betrag().divide(empfaenger.size());

      for (Person person : empfaenger) {
        Money saldoDesSchuldners = saldoDerPersonen.get(person);
        saldoDerPersonen.put(person, saldoDesSchuldners.subtract(anteilProPerson));
      }
    }
  }

}
