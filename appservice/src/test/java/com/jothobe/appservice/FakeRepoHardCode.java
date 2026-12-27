package com.jothobe.appservice;

import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Person;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class FakeRepoHardCode implements SplitterRepository {
  /**
   * alle Gruppen, die existieren.
   */
  private final List<Gruppe> gruppen;

  /**
   * Enthaelt fuer jede Person die Gruppen, in der sie ist.
   */
  private final Map<Person, List<Gruppe>> mapGruppenZuPerson;

  public FakeRepoHardCode(List<Gruppe> gruppen, Map<Person, List<Gruppe>> mapGruppenZuPerson) {
    this.gruppen = gruppen;
    this.mapGruppenZuPerson = mapGruppenZuPerson;
  }


  @Override
  public Optional<Gruppe> findById(Long id) {
    for (Gruppe gruppe : gruppen) {
      if (gruppe.getId().equals(id)) {
        return Optional.of(gruppe);
      }
    }
    return Optional.empty();
  }


  /**
   * Gibt das Optional der Liste an Gruppen einer Person aus.
   *
   * @param personName Person dessen Gruppen ausgegeben werden
   * @return  ein Optional welches die Liste von Gruppen enthaelt
   */
  @Override
  public Optional<List<Gruppe>> getGruppenDerPerson(String personName) {
    if (mapGruppenZuPerson.containsKey(new Person(personName))) {
      return Optional.of(mapGruppenZuPerson.get(new Person(personName)));
    }
    return Optional.of(new ArrayList<>());
  }

  /**
   * Speichert neue Gruppe und ordnet sie der Mitglieder zu.
   *
   * @param gruppe die zu speichernde Grupe
   * @return die gespeicherte Gruppe
   */
  @Override
  public Gruppe save(Gruppe gruppe) {
    Gruppe neueGruppe = gruppe;
    if (!gruppen.contains(gruppe)) {
      neueGruppe = new Gruppe((long) gruppen.size(), gruppe.getName(),
          gruppe.getMitglieder().stream().map(Person::name)
              .collect(Collectors.toList()), gruppe.getAusgaben());
      gruppen.add(neueGruppe);
    }
    mappingGruppePerson(neueGruppe);

    return neueGruppe;
  }

  private void mappingGruppePerson(Gruppe neueGruppe) {
    for (Person person : neueGruppe.getMitglieder()) {

      if (mapGruppenZuPerson.containsKey(person)
          && !mapGruppenZuPerson.get(person).contains(neueGruppe)) {
        mapGruppenZuPerson.get(person).add(neueGruppe);
      } else if (!mapGruppenZuPerson.containsKey(person)) {
        mapGruppenZuPerson.put(person, new ArrayList<Gruppe>(Arrays.asList(neueGruppe)));
      }
    }
  }
}
