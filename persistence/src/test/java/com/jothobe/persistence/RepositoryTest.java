package com.jothobe.persistence;

import com.jothobe.appservice.SplitterRepository;
import com.jothobe.domain.Ausgabe;
import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Person;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJdbcTest
@ContextConfiguration(classes = TestApp.class)
@ActiveProfiles("test")
public class RepositoryTest {

  @Autowired
  SpringDataSplitterRepository springRepo;

  SplitterRepository repo;

  @BeforeEach
  void initRepo() {
    repo = new SplitterRepositoryImpl(springRepo);
  }


  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von Gruppen weist Id zu")
  void test01() {
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());

    Gruppe gruppeMitId = repo.save(gruppe);

    assertThat(gruppeMitId.getId()).isNotNegative();
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von zwei Gruppen weist unterschiedliche Ids zu")
  void test02() {
    Gruppe gruppe1 = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());
    Gruppe gruppe2 = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());

    Gruppe gruppeMitId1 = repo.save(gruppe1);
    Gruppe gruppeMitId2 = repo.save(gruppe2);

    assertThat(gruppeMitId1.getId()).isNotEqualTo(gruppeMitId2.getId());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von Gruppen erhaelt GruppenName")
  void test03() {
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());

    Gruppe gruppeMitId = repo.save(gruppe);

    assertThat(gruppeMitId.getName()).isEqualTo(gruppe.getName());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von Gruppen erhaelt Ausgaben")
  void test04() {
    Person peter = new Person("Peter");
    Person olga = new Person("olga");
    Ausgabe ausgabe1 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(22, "EUR"), "Essen");
    Ausgabe ausgabe2 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(22, "EUR"), "Essen");
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of(ausgabe1, ausgabe2));

    Gruppe gruppeMitId = repo.save(gruppe);

    assertThat(gruppeMitId.getAusgaben()).isEqualTo(gruppe.getAusgaben());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von Gruppen erhaelt Mitglieder")
  void test05() {
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());

    Gruppe gruppeMitId = repo.save(gruppe);

    assertThat(gruppeMitId.getMitglieder()).isEqualTo(gruppe.getMitglieder());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von Gruppen erhaelt Attribut geschlossen")
  void test06() {
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());

    Gruppe gruppeMitId = repo.save(gruppe);

    assertThat(gruppeMitId.getGeschlossen()).isEqualTo(gruppe.getGeschlossen());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql", "classpath:db/migration/V3__test_Data.sql"})
  @DisplayName("Repo gibt Liste mit Gruppen einer Person zurueck")
  void test08() {
    assertThat(repo.getGruppenDerPerson("peter").isPresent());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql", "classpath:db/migration/V3__test_Data.sql"})
  @DisplayName("Repo gibt Liste mit allen Gruppen einer Person zurueck")
  void test09() {
    List<Gruppe> gruppenVonPeter = repo.getGruppenDerPerson("peter").get();

    assertThat(gruppenVonPeter.size()).isEqualTo(2);
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql", "classpath:db/migration/V3__test_Data.sql"})
  @DisplayName("Repo gibt keine Liste mit Gruppen einer Person zurueck, wenn die Person in keiner Gruppe ist")
  void test10() {
    assertThat(repo.getGruppenDerPerson("susanne").isEmpty());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql", "classpath:db/migration/V3__test_Data.sql"})
  @DisplayName("vorhandene gruppenId liefert Gruppe zuruek")
  void test11() {
    Optional<Gruppe> optionalGruppe = repo.findById(1L);

    assertThat(optionalGruppe.isPresent());
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql", "classpath:db/migration/V3__test_Data.sql"})
  @DisplayName("nicht vorhandene gruppenId liefert keine Gruppe zuruek")
  void test12() {
    Optional<Gruppe> optionalGruppe = repo.findById(100L);

    assertThat(optionalGruppe.isEmpty());
  }
  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Speichern von geaenderten Gruppe")
  void test13() {
    Gruppe gruppe = new Gruppe("Gruppe1", List.of("Peter", "Olga"), List.of());
    Gruppe bearbeiteteGruppe = new Gruppe(1L,"Gruppe1", List.of("Peter", "Olga","Sofia"), List.of());

    repo.save(gruppe);
    repo.save(bearbeiteteGruppe);

    assertThat(repo.findById(1L).get().getMitglieder().size()).isEqualTo(3);
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Repo speichert Liste der Mitglieder in richtiger Reihenfolge")
  void test14() {
    Gruppe gruppe =  new Gruppe("Gruppe1", List.of("Peter", "Olga","Sofia","alex"), List.of());

    Gruppe gespeicherteGruppe = repo.save(gruppe);

    assertThat(gespeicherteGruppe.getMitglieder()).containsExactly(new Person("Peter"),
        new Person("Olga"), new Person("Sofia"),new Person("alex"));
  }

  @Test
  @Sql({"classpath:db/migration/resetTable.sql", "classpath:db/migration/V1__init_Tables.sql"})
  @DisplayName("Repo speichert Liste der Ausgaben in richtiger Reihenfolge")
  void test15() {
    Person peter = new Person("Peter");
    Person olga = new Person("Olga");
    Ausgabe ausgabe1 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(12, "EUR"), "Essen");
    Ausgabe ausgabe2 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(55, "EUR"), "Trinken");
    Ausgabe ausgabe3 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(22, "EUR"), "Taxi");
    Ausgabe ausgabe4 = new Ausgabe(peter, List.of(peter, olga),
        Money.of(1.11, "EUR"), "Fruehstueck");
    Gruppe gruppe =  new Gruppe("Gruppe1", List.of("Peter", "Olga","Sofia"),
        List.of(ausgabe1, ausgabe2, ausgabe3, ausgabe4));

    Gruppe gespeicherteGruppe = repo.save(gruppe);

    assertThat(gespeicherteGruppe.getAusgaben()).containsExactly(ausgabe1, ausgabe2, ausgabe3, ausgabe4);

  }
}
