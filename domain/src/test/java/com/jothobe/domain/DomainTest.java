package com.jothobe.domain;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


public class DomainTest {
  @Test
  @DisplayName("Ausgaben koennen nur fuer Mitglieder der Gruppe getaetigt werden")
  void test01() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());

    PersonNichtInGruppeException exception = assertThrows(PersonNichtInGruppeException.class,
        () -> gruppe.addAusgabe("Thomas", List.of("Friedrich", "Ben"), 22.23, "Ball spielen"));

    assertThat(exception.getMessage()).contains("Person ist nicht in der Gruppe");
  }

  @Test
  @DisplayName("Person ist ein Wertobjeckt")
  void test02() {
    Person person1 = new Person("Ben-Jonas");
    Person person2 = new Person("Ben-Jonas");

    assertThat(person2.equals(person1)).isTrue();
  }

  @Test
  @DisplayName("Identische Ausgabe werden als unterschiedliche Behandelt")
  void test03() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());

    gruppe.addAusgabe("Thomas", List.of("Fabian"), 200.5, "Hilfe fuers Praktikum");
    gruppe.addAusgabe("Thomas", List.of("Fabian"), 200.5, "Hilfe fuers Praktikum");

    assertThat(gruppe.getAusgaben().size()).isEqualTo(2);
  }

  @Test
  @DisplayName("Gruppe mit Ausgabe kann keine neuen Mitglieder hinzufuegen")
  void test04() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());
    gruppe.addAusgabe("Thomas", List.of("Fabian"), 200.5, "Hilfe fuers Praktikum");

    KeineNeuenMitgliederException exception = assertThrows(KeineNeuenMitgliederException.class,
        () -> gruppe.addMitglied("Karl"));

    assertThat(exception.getMessage()).isEqualTo("Nach Ausgabe keine neuen Mitglieder mehr");
  }

  @Test
  @DisplayName("Man kann die Gruppe schliessen")
  void test05() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());

    gruppe.schliesseGruppe();

    assertThat(gruppe.getGeschlossen()).isTrue();
  }

  @Test
  @DisplayName("Man kann keine Ausgaben hinzufuegen, wenn die Gruppe geschlossen ist")
  void test06() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());
    gruppe.schliesseGruppe();

    boolean hinzugefuegt = gruppe.addAusgabe("Thomas",
        List.of("Fabian"), 200.5, "Hilfe fuers Praktikum");

    assertThat(hinzugefuegt).isFalse();
  }

  @Test
  @DisplayName("Man kann keine Mitglieder hinzufuegen, wenn die Gruppe geschlossen ist")
  void test07() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());
    gruppe.schliesseGruppe();

    boolean hinzugefuegt = gruppe.addMitglied("Karl");

    assertThat(hinzugefuegt).isFalse();
  }

  @Test
  @DisplayName("Zahler kann nicht nur fuer sich selber zahlen")
  void test08() {
    Gruppe gruppe = new Gruppe(1L, "neueGruppe",
        List.of("Thomas", "Ben", "Jonas", "Fabian"), new ArrayList<>());

    boolean hinzugefuegt = gruppe.addAusgabe("Ben", List.of("Ben"), 33.0, "Essen");

    assertThat(hinzugefuegt).isFalse();

  }
}
