package com.jothobe.persistence;

import com.jothobe.persistence.datenobjekte.Gruppe;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataSplitterRepository extends CrudRepository<Gruppe, Long> {

  @Query("SELECT * FROM gruppe inner join person on  gruppe.id = person.gruppe  WHERE person.name = :personName  ")
  Optional<List<Gruppe>> findGruppesByPerson(String personName);

}
