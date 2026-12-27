package com.jothobe.domain;

import java.util.List;
import org.javamoney.moneta.Money;


public record Ausgabe(Person zahler, List<Person> empfaenger, Money betrag, String aktivitaet) {
  public Ausgabe(Person zahler, List<Person> empfaenger, Money betrag, String aktivitaet) {
    this.zahler = zahler;
    this.empfaenger = List.copyOf(empfaenger);
    this.betrag = betrag;
    this.aktivitaet = aktivitaet;
  }

  public boolean contains(String name) {
    if (zahler.name().equals(name) || empfaenger.contains(new Person(name))) {
      return true;
    }
    return false;
  }

  public Double centBetrag() {
    return betrag.multiply(100).getNumber().doubleValueExact();
  }
}
