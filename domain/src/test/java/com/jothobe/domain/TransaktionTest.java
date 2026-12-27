package com.jothobe.domain;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


public class TransaktionTest {
  List<Ausgabe> ausgaben;
  List<Person> personen;

  @BeforeEach
  void erstelleListen() {
    ausgaben = new ArrayList<>();
    personen = new ArrayList<>();
  }

  @Test
  @DisplayName("Szenario 1: Summieren von Ausgaben")
  void test01() {
    Person a = new Person("a");
    Person b = new Person("b");
    personen.addAll(List.of(a, b));
    ausgaben.add(new Ausgabe(a, List.of(a, b), Money.of(10, "EUR"), "Laufen"));
    ausgaben.add(new Ausgabe(a, List.of(a, b), Money.of(20, "EUR"), "Springen"));
    List<Transaktion> erwarteteTransaktionen = List.of(new Transaktion(b.name(), a.name(), Money.of(15, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen).isEqualTo(erwarteteTransaktionen);
  }

  @Test
  @DisplayName("Szenario 2: Ausgleich von Ausgaben")
  void test02() {
    Person a = new Person("a");
    Person b = new Person("b");
    personen.addAll(List.of(a, b));
    ausgaben.add(new Ausgabe(a, List.of(a, b), Money.of(10, "EUR"), "Spass haben"));
    ausgaben.add(new Ausgabe(b, List.of(a, b), Money.of(20, "EUR"), "saufen"));
    List<Transaktion> erwarteteTransaktionen = List.of(new Transaktion(a.name(), b.name(), Money.of(5, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen).isEqualTo(erwarteteTransaktionen);
  }

  @Test
  @DisplayName("Szenario 3: Zahlung ohne eigene Beteiligung")
  void test03() {
    Person a = new Person("a");
    Person b = new Person("b");
    personen.addAll(List.of(a, b));
    ausgaben.add(new Ausgabe(a, List.of(b), Money.of(10, "EUR"), "Einkaufen"));
    ausgaben.add(new Ausgabe(a, List.of(a, b), Money.of(20, "EUR"), "Urlaub buchen"));
    List<Transaktion> erwarteteTransaktionen = List.of(new Transaktion(b.name(), a.name(), Money.of(20, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen).isEqualTo(erwarteteTransaktionen);
  }

  @Test
  @DisplayName("Szenario 4: Ringausgleich")
  void test04() {
    Person a = new Person("a");
    Person b = new Person("b");
    Person c = new Person("c");
    personen.addAll(List.of(a, b, c));
    ausgaben.add(new Ausgabe(a, List.of(a, b), Money.of(10, "EUR"), "Einkaufen"));
    ausgaben.add(new Ausgabe(b, List.of(c, b), Money.of(10, "EUR"), "Urlaub buchen"));
    ausgaben.add(new Ausgabe(c, List.of(c, a), Money.of(10, "EUR"), "Programmieren"));
    List<Transaktion> erwarteteTransaktionen = List.of();

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen).isEqualTo(erwarteteTransaktionen);
  }

  @Test
  @DisplayName("Szenario 5: Beispiel aus der Einfuehrung")
  void test05() {
    Person a = new Person("Anton");
    Person b = new Person("Berta");
    Person c = new Person("Christian");
    personen.addAll(List.of(a, b, c));
    ausgaben.add(new Ausgabe(a, List.of(a, b, c), Money.of(60, "EUR"), "Einkaufen"));
    ausgaben.add(new Ausgabe(b, List.of(a, c, b), Money.of(30, "EUR"), "Urlaub buchen"));
    ausgaben.add(new Ausgabe(c, List.of(c, b), Money.of(100, "EUR"), "Programmieren"));
    List<Transaktion> erwarteteTransaktionen = List.of(new Transaktion(b.name(), a.name(), Money.of(30, "EUR")),
        new Transaktion(b.name(), c.name(), Money.of(20, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen).isEqualTo(erwarteteTransaktionen);
  }

  @Test
  @DisplayName("Szenario 6: Beispiel aus der Aufgabenstellung")
  void test06() {
    Person a = new Person("Anton");
    Person b = new Person("Berta");
    Person c = new Person("Christian");
    Person d = new Person("Dora");
    Person e = new Person("Erika");
    Person f = new Person("Finja");
    personen.addAll(List.of(a, b, c, d, e, f));
    ausgaben.add(new Ausgabe(a, List.of(a, b, c, d, e, f), Money.of(564, "EUR"), "Hotelzimmer"));
    ausgaben.add(new Ausgabe(b, List.of(a, b), Money.of(38.58, "EUR"), "Benzin (Hinweg)"));
    ausgaben.add(new Ausgabe(b, List.of(d, a, b), Money.of(38.58, "EUR"), "Benzin (Rueckweg)"));
    ausgaben.add(new Ausgabe(c, List.of(c, e, f), Money.of(82.11, "EUR"), "Benzin"));
    ausgaben.add(new Ausgabe(d, List.of(a, b, c, d, e, f), Money.of(96, "EUR"), "Staedtetour"));
    ausgaben.add(new Ausgabe(f, List.of(b, e, f), Money.of(95.37, "EUR"), "Theatervorstellung"));
    List<Transaktion> erwarteteTransaktionen = List.of(
        new Transaktion(d.name(), a.name(), Money.of(26.86, "EUR")),
        new Transaktion(c.name(), a.name(), Money.of(55.26, "EUR")),
        new Transaktion(f.name(), a.name(), Money.of(73.79, "EUR")),
        new Transaktion(b.name(), a.name(), Money.of(96.78, "EUR")),
        new Transaktion(e.name(), a.name(), Money.of(169.16, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);
    assertThat(transaktionen.size()).isEqualTo(erwarteteTransaktionen.size());
    assertThat(transaktionen.containsAll(erwarteteTransaktionen)).isTrue();
  }

  @Test
  @DisplayName("Szenario 7: Minimierung")
  void test07() {
    Person a = new Person("Anton");
    Person b = new Person("Berta");
    Person c = new Person("Christian");
    Person d = new Person("Dora");
    Person e = new Person("Erika");
    Person f = new Person("Finja");
    Person g = new Person("Georgie");
    personen.addAll(List.of(a, b, c, d, e, f, g));
    ausgaben.add(new Ausgabe(d, List.of(d, f), Money.of(20, "EUR"), "Hotelzimmer"));
    ausgaben.add(new Ausgabe(g, List.of(b), Money.of(10, "EUR"), "Benzin (Hinweg)"));
    ausgaben.add(new Ausgabe(e, List.of(a, c, e), Money.of(75, "EUR"), "Benzin (Rueckweg)"));
    ausgaben.add(new Ausgabe(f, List.of(a, f), Money.of(50, "EUR"), "Benzin"));
    ausgaben.add(new Ausgabe(e, List.of(d), Money.of(40, "EUR"), "Staedtetour"));
    ausgaben.add(new Ausgabe(f, List.of(b, f), Money.of(40, "EUR"), "Theatervorstellung"));
    ausgaben.add(new Ausgabe(f, List.of(c), Money.of(5, "EUR"), "Theatervorstellung"));
    ausgaben.add(new Ausgabe(g, List.of(a), Money.of(30, "EUR"), "Theatervorstellung"));
    List<Transaktion> erwarteteTransaktionen = List.of(
        new Transaktion(a.name(), f.name(), Money.of(40, "EUR")),
        new Transaktion(a.name(), g.name(), Money.of(40, "EUR")),
        new Transaktion(b.name(), e.name(), Money.of(30, "EUR")),
        new Transaktion(c.name(), e.name(), Money.of(30, "EUR")),
        new Transaktion(d.name(), e.name(), Money.of(30, "EUR")));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);
    assertThat(transaktionen.size()).isEqualTo(erwarteteTransaktionen.size());
    assertThat(transaktionen.containsAll(erwarteteTransaktionen)).isTrue();
  }

  @Test
  @DisplayName("Bei keinen Ausgaben existieren keine Transaktionen")
  void test08() {
    Person a = new Person("a");
    Person b = new Person("b");
    personen.addAll(List.of(a, b));

    List<Transaktion> transaktionen = MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, personen);

    assertThat(transaktionen.isEmpty());
  }
}
