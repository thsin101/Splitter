package com.jothobe.domain;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.javamoney.moneta.Money;


public class Gruppe {
  /**
   * Identifier (wie in Datenbank).
   */
  private final Long id;

  /**
   * Name der Gruppe.
   */
  private final String name;

  private boolean geschlossen;
  private boolean hinzufuegenmoeglich;

  /**
   * Personen, die in der Gruppe sind.
   */
  private final List<Person> mitglieder;

  private final List<Ausgabe> ausgaben;


  public Gruppe(Long id, String name, List<String> mitgliederName, List<Ausgabe> ausgaben) {
    this.id = id;
    this.name = name;
    this.mitglieder = convertNamenZuPersonen(mitgliederName);
    this.ausgaben = ausgaben;
    this.hinzufuegenmoeglich = ausgaben.isEmpty();
  }

  public Gruppe(String name, List<String> mitgliederName, List<Ausgabe> ausgaben) {
    this.id = -1L;
    this.name = name;
    this.mitglieder = convertNamenZuPersonen(mitgliederName);
    this.ausgaben = ausgaben;
    this.hinzufuegenmoeglich = ausgaben.isEmpty();
  }

  public boolean getGeschlossen() {
    return geschlossen;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<Person> getMitglieder() {
    return mitglieder;
  }

  public List<Ausgabe> getAusgaben() {
    return ausgaben;
  }

  private List<Person> convertNamenZuPersonen(List<String> mitgliederNamen) {
    return mitgliederNamen.stream().map(Person::new).collect(Collectors.toList());
  }

  /**
   * Prueft, ob die uebergebene Person in der Gruppe ist.
   *
   * @param personName zu pruefende Person
   * @return true, wenn Person Mitglied ist
   */
  public boolean istMitglied(String personName) {
    return mitglieder.contains(new Person(personName));
  }

  /**
   * Schliesst die aktuelle Gruppe.
   */
  public void schliesseGruppe() {
    geschlossen = true;
  }

  /**
   * Fuegt eine Person der Gruppe hinzu.
   *
   * @param neuePerson hinzugefuegte Person
   * @return true, wenn Person hinzugefuegt
   */
  public boolean addMitglied(String neuePerson) {
    if (geschlossen) {
      return false;
    }
    if (hinzufuegenmoeglich) {
      return mitglieder.add(new Person(neuePerson));
    }
    throw new KeineNeuenMitgliederException();
  }

  /**
   * Berechnet die Transaktionen aus den Ausgaben.
   *
   * @return Transaktionen zum Ausgleich der Ausgaben
   */
  public List<Transaktion> berechneTransaktionen() {
    return MinimalerTransaktionsrechner.berechneTransaktionen(ausgaben, mitglieder);
  }

  /**
   * Fuegt eine Ausgabe der Gruppe hinzu.
   * Es wird geprueft, dass nicht an sich selber gezahlt wird und
   * dass die Person in der Gruppe ist.
   *
   * @param zahler     Name des Zahler in der Gruppe
   * @param empfaenger Empfaenger der Ausgabe
   * @param betrag     Gesamte ausgegebene Summe
   * @param aktivitaet Aktivitaet fuer die Ausgabe
   * @return true, wenn Ausgabe hinzugefuegt wurde
   * @throws PersonNichtInGruppeException Person ist nicht in Gruppe
   */
  public boolean addAusgabe(String zahler, List<String> empfaenger,
                            double betrag, String aktivitaet) {
    hinzufuegenmoeglich = false;
    if (geschlossen || (empfaenger.size() == 1 && empfaenger.contains(zahler))) {
      return false;
    }
    List<Person> empfaengerperson = convertNamenZuPersonen(empfaenger);
    if (!mitglieder.containsAll(empfaengerperson)) {
      throw new PersonNichtInGruppeException();
    }
    return ausgaben.add(new Ausgabe(new Person(zahler), empfaengerperson,
        Money.of(betrag, "EUR"), aktivitaet));
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Gruppe gruppe = (Gruppe) o;
    return Objects.equals(id, gruppe.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
