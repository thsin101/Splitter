package com.jothobe.appservice;

import com.jothobe.domain.Gruppe;
import java.util.List;
import java.util.Optional;


public interface SplitterRepository {

  /**
   * Gibt Gruppe mit der Id aus.
   *
   * @param id Id der Gruppe
   * @return Optional der Grupppe mit der Id
   */
  Optional<Gruppe> findById(Long id);

  /**
   * Gibt die Gruppen einer Person aus.
   *
   * @param personName Person deren Gruppen gesucht werden
   * @return Optional von Liste der Gruppen
   */
  Optional<List<Gruppe>> getGruppenDerPerson(String personName);

  /**
   * Speichert Gruppe.
   *
   * @param gruppe Gruppe zum Speichern
   * @return Gespeicherte Gruppe
   */
  Gruppe save(Gruppe gruppe);
}
