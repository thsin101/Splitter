package com.jothobe.persistence;

import com.jothobe.appservice.SplitterRepository;
import com.jothobe.domain.Gruppe;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SplitterRepositoryImpl implements SplitterRepository {

  private final SpringDataSplitterRepository repo;

  public SplitterRepositoryImpl(SpringDataSplitterRepository repo) {
    this.repo = repo;
  }

  @Override
  public Optional<Gruppe> findById(Long id) {
    return ObjectConverter.jdbcToDomainOptionalGruppe(repo.findById(id));
  }

  @Override
  public Optional<List<Gruppe>> getGruppenDerPerson(String personName) {
    return ObjectConverter.jdbcToDomainOptionalGruppen(repo.findGruppesByPerson(personName));
  }

  @Override
  public Gruppe save(com.jothobe.domain.Gruppe gruppe) {
    var saved = repo.save(ObjectConverter.domainToJdbcGruppe(gruppe));
    return ObjectConverter.jdbcToDomainGruppe(repo.findById(saved.id()).get());
  }
}
