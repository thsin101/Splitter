package com.jothobe.persistence.datenobjekte;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.List;

public record Ausgabe(@Id Long id, String zahler, List<Empfaenger> empfaenger, Double betrag, String aktivitaet) {
  public Ausgabe( String zahler, List<Empfaenger> empfaenger, Double betrag, String aktivitaet) {
    this(null, zahler, empfaenger, betrag, aktivitaet);
  }
@PersistenceCreator
  public Ausgabe(Long id, String zahler, List<Empfaenger> empfaenger, Double betrag, String aktivitaet) {
    this.id = id;
    this.zahler = zahler;
    this.empfaenger = empfaenger;
    this.betrag = betrag;
    this.aktivitaet = aktivitaet;
  }
}
