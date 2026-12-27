package com.jothobe.appservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Person;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


public class FakeRepoTest {
  FakeRepoHardCode fakeRepoHardCode;

  @BeforeEach
  void getFakeRepoHardCode() {
    Map<Person, List<Gruppe>> mapGruppenZuPerson = new HashMap<>();
    fakeRepoHardCode = new FakeRepoHardCode(new ArrayList<>(), mapGruppenZuPerson);

  }

  @Test
  @DisplayName("Gruppe lässt sich hinzufuegen")
  void test01() {
    Gruppe temp =
        new Gruppe(0L, "Test", new ArrayList<>(Arrays.asList("Ben-Jonas")), new ArrayList<>());

    Gruppe testGruppe = fakeRepoHardCode.save(temp);

    assertThat(fakeRepoHardCode.findById(0L)).contains(temp);
  }

  @Test
  @DisplayName("Gruppen einer Person wird ausgegeben")
  void test02() {
    Gruppe temp =
        new Gruppe("Test", new ArrayList<>(Arrays.asList("Ben-Jonas")), new ArrayList<>());

    Gruppe testGruppe = fakeRepoHardCode.save(temp);

    assertThat(fakeRepoHardCode.getGruppenDerPerson("Ben-Jonas").get()).contains(testGruppe);
  }

  @Test
  @DisplayName("Gruppen Id wird immer von fakeRepo neu gesetzt")
  void test03() {
    Gruppe temp =
        new Gruppe(5L, "Test", new ArrayList<>(Arrays.asList("Ben-Jonas")), new ArrayList<>());

    Gruppe testGruppe = fakeRepoHardCode.save(temp);

    assertThat(testGruppe.getId()).isNotEqualTo(temp.getId());
  }

  @Test
  @DisplayName("Gruppen Id wird immer von fakeRepo gesetzt")
  void test04() {
    Gruppe temp =
        new Gruppe("Test", new ArrayList<>(Arrays.asList("Ben-Jonas")), new ArrayList<>());

    Gruppe testGruppe = fakeRepoHardCode.save(temp);

    assertThat(testGruppe.getId()).isNotEqualTo(temp.getId());
  }
}
