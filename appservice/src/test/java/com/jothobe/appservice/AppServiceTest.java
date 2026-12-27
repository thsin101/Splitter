package com.jothobe.appservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Person;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


public class AppServiceTest {

  @Test
  @DisplayName("Beim Erstellen einer Gruppe wird die Person hinzugefuegt")
  void test01() {
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);
    int anzahlVorherigerGruppen = splitterService.getGruppenDerPerson("BenJonas").size();

    splitterService.createGruppe("BenJonas", "neueGruppe");

    assertThat(splitterService.getGruppenDerPerson("BenJonas").size())
        .isEqualTo(anzahlVorherigerGruppen + 1);
  }

  @Test
  @DisplayName("Man kann Personen in Gruppe hinnzufuegen")
  void test02() {
    Person hinzufuegendePerson = new Person("Thomas");
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);
    Gruppe neueGruppe = splitterService.createGruppe("Ben-Jonas", "neueGruppe");

    splitterService.addPersonZuGruppe(neueGruppe.getId(), "Thomas");

    assertThat(neueGruppe.getMitglieder()).contains(hinzufuegendePerson);
  }

  @Test
  @DisplayName("Nicht hinzugefuegte Person ist nicht in Gruppe")
  void test03() {
    String personName = "Ben-Jonas";
    Person nichtHinzugefuegtePerson = new Person("Thomas");
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);

    Gruppe neueGruppe = splitterService.createGruppe(personName, "neueGruppe");
    splitterService.addPersonZuGruppe(neueGruppe.getId(), "Klaus");

    assertThat(neueGruppe.getMitglieder()).doesNotContain(nichtHinzugefuegtePerson);
  }

  @Test
  @DisplayName("Personen können mehrere Gruppen haben")
  void test04() {
    String personName = "Ben-Jonas";
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);

    splitterService.createGruppe(personName, "neueGruppe1");
    splitterService.createGruppe(personName, "neueGruppe2");
    splitterService.createGruppe(personName, "neueGruppe3");

    assertThat(splitterService.getGruppenDerPerson(personName).size()).isEqualTo(3);
  }

  @Test
  @DisplayName("Gruppennamen sind nicht einzigartig")
  void test05() {
    String personName = "Ben-Jonas";
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);

    splitterService.createGruppe(personName, "neueGruppe");
    splitterService.createGruppe(personName, "neueGruppe");
    splitterService.createGruppe(personName, "neueGruppe");

    assertThat(splitterService.getGruppenDerPerson(personName).size()).isEqualTo(3);
  }

  @Test
  @DisplayName("Neue Ausgabe wird hinzugefügt")
  void test06() {
    String personName = "Ben-Jonas";
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);
    Gruppe gruppe = splitterService.createGruppe(personName, "neueGruppe");
    splitterService.addPersonZuGruppe(gruppe.getId(), "Joseph");

    splitterService.addAusgabezuGruppe(gruppe.getId(), "Joseph",
        List.of("Ben-Jonas"), 222.3, "Laufen");

    assertThat(gruppe.getAusgaben().size()).isEqualTo(1);
  }

  @Test
  @DisplayName("Gruppen koennen geschlossen werden")
  void test07() {
    String personName = "Ben-Jonas";
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);
    Gruppe gruppe = splitterService.createGruppe(personName, "neueGruppe");

    splitterService.schliesseGruppe(gruppe.getId());

    assertThat(splitterService.getGruppeById(gruppe.getId()).getGeschlossen()).isTrue();
  }

  @Test
  @DisplayName("Transaktionen einer Gruppe können geladen werden")
  void test08() {
    SplitterRepository mockRepo = mock(SplitterRepository.class);
    Gruppe gruppe = mock(Gruppe.class);
    SplitterService splitterService = new SplitterService(mockRepo);
    when(mockRepo.findById(any())).thenReturn(Optional.of(gruppe));

    splitterService.berechneTransaktionen(1L);

    verify(gruppe).berechneTransaktionen();
  }

  @Test
  @DisplayName("Personen, die nicht in der Gruppe sind, ist Zugrif nicht erlaubt")
  void test09() {
    SplitterRepository mockRepo = mock(SplitterRepository.class);
    Gruppe gruppe = mock(Gruppe.class);
    when(gruppe.istMitglied("Peter")).thenReturn(false);
    SplitterService splitterService = new SplitterService(mockRepo);
    when(mockRepo.findById(0L)).thenReturn(Optional.of(gruppe));

    assertThat(splitterService.darfZugreifen(0L, "Peter")).isFalse();
  }

  @Test
  @DisplayName("Beim Erstellen einer Gruppe mit mehreren Personen werden alle hinzugefügt")
  void test10() {
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    SplitterRepository fakeRepoHardCode =
        new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);
    SplitterService splitterService = new SplitterService(fakeRepoHardCode);
    List<String> personen = List.of("Pete", "Gandalf", "Frodo");

    Gruppe neueGruppe = splitterService.createGruppe("neueGruppe", personen);

    assertThat(splitterService.getGruppeById(neueGruppe.getId()).getMitglieder().containsAll(personen));
  }


}
