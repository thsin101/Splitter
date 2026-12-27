package com.jothobe.persistence;

import com.jothobe.persistence.datenobjekte.Ausgabe;
import com.jothobe.persistence.datenobjekte.Empfaenger;
import com.jothobe.persistence.datenobjekte.Gruppe;
import com.jothobe.persistence.datenobjekte.Person;
import org.javamoney.moneta.Money;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

class ObjectConverter {

  static Optional<com.jothobe.domain.Gruppe> jdbcToDomainOptionalGruppe(Optional<Gruppe> optionalJdbcGruppe) {
    if (optionalJdbcGruppe.isEmpty()) {
      return Optional.empty();
    }
    com.jothobe.domain.Gruppe domainGruppe = jdbcToDomainGruppe(optionalJdbcGruppe.get());
    return Optional.of(domainGruppe);
  }

  static com.jothobe.domain.Gruppe jdbcToDomainGruppe(Gruppe jdbcGruppe) {
    com.jothobe.domain.Gruppe domainGruppe = new com.jothobe.domain.Gruppe(jdbcGruppe.id(),
        jdbcGruppe.name(),
        jdbcPersonenToStrings(jdbcGruppe.mitglieder()),
        jdbcToDomainAusgaben(jdbcGruppe.Ausgaben()));
    if (jdbcGruppe.geschlossen()) {
      domainGruppe.schliesseGruppe();
    }
    return domainGruppe;
  }

  static List<com.jothobe.domain.Ausgabe> jdbcToDomainAusgaben(List<Ausgabe> jdbcAusgaben) {
    return jdbcAusgaben.stream()
        .map(ausgabe -> new com.jothobe.domain.Ausgabe(
            new com.jothobe.domain.Person(ausgabe.zahler()),
            jdbcToDomainPersonen(ausgabe.empfaenger()),
            Money.of(ausgabe.betrag(), "EUR"),
            ausgabe.aktivitaet())).collect(Collectors.toList());
  }

  private static List<com.jothobe.domain.Person> jdbcToDomainPersonen(List<Empfaenger> empfaenger) {
    return empfaenger.stream().map(ObjectConverter::jdbcToDomainPerson)
        .collect(Collectors.toList());
  }

  private static com.jothobe.domain.Person jdbcToDomainPerson(Empfaenger jdbcPerson) {
    return new com.jothobe.domain.Person(jdbcPerson.name());
  }

  private static List<String> jdbcPersonenToStrings(List<Person> mitglieder) {
    return mitglieder.stream().map(Person::name).collect(Collectors.toList());
  }

  static Optional<List<com.jothobe.domain.Gruppe>> jdbcToDomainOptionalGruppen(Optional<List<Gruppe>> jdbcOptionalGruppen) {
    if (jdbcOptionalGruppen.isEmpty()) {
      return Optional.empty();
    }
    List<Gruppe> jdbcGruppen = jdbcOptionalGruppen.get();
    List<com.jothobe.domain.Gruppe> domainGruppen = jdbcGruppen.stream().map(ObjectConverter::jdbcToDomainGruppe).collect(Collectors.toList());
    return Optional.of(domainGruppen);
  }

  static Gruppe domainToJdbcGruppe(com.jothobe.domain.Gruppe gruppe) {
    if (gruppe.getId() < 0) {
      return new Gruppe(null, gruppe.getName(), domainToJdbcPersonen(gruppe.getMitglieder()), gruppe.getGeschlossen(), domainToJdbcAusgaben(gruppe.getAusgaben()));
    }
    return new Gruppe(gruppe.getId(), gruppe.getName(), domainToJdbcPersonen(gruppe.getMitglieder()), gruppe.getGeschlossen(), domainToJdbcAusgaben(gruppe.getAusgaben()));
  }

  private static Empfaenger domainToJdbcEmpfaenger(com.jothobe.domain.Person person) {
    return new Empfaenger(person.name());
  }

  private static List<Empfaenger> domainToJdbcEmpfaenger(List<com.jothobe.domain.Person> domainPersonen) {
    return domainPersonen.stream().map(ObjectConverter::domainToJdbcEmpfaenger).collect(Collectors.toList());
  }

  private static Ausgabe domainToJdbcAusgabe(com.jothobe.domain.Ausgabe domainAusgabe) {
    return new Ausgabe(domainAusgabe.zahler().name(),
        domainToJdbcEmpfaenger(domainAusgabe.empfaenger()),
        domainAusgabe.betrag().getNumber().doubleValueExact(),
        domainAusgabe.aktivitaet());
  }

  private static List<Ausgabe> domainToJdbcAusgaben(List<com.jothobe.domain.Ausgabe> domainAusgaben) {
    return domainAusgaben.stream().map(ObjectConverter::domainToJdbcAusgabe).collect(Collectors.toList());
  }

  private static Person domainToJdbcPerson(com.jothobe.domain.Person person) {
    return new Person(person.name());
  }

  private static List<Person> domainToJdbcPersonen(List<com.jothobe.domain.Person> domainMitglieder) {
    return domainMitglieder.stream()
        .map(ObjectConverter::domainToJdbcPerson).collect(Collectors.toList());
  }
}
