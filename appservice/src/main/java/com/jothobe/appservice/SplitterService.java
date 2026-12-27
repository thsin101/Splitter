package com.jothobe.appservice;

import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Transaktion;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;


public class SplitterService {

  @Autowired
  @Lazy
  public  SplitterService self;

  private final SplitterRepository repo;

  public SplitterService(SplitterRepository repository) {
    this.repo = repository;
  }


  public Gruppe getGruppeById(Long id) {
    return getGruppe(id);
  }

  /**
   * Erstellt eine neue Gruppe.
   *
   * @param personName  Gruender der Gruppe
   * @param gruppenName Name der Gruppe
   * @return gibt erstellte Gruppe zurueck
   */
  public Gruppe createGruppe(String personName, String gruppenName) {
    Gruppe gruppe = new Gruppe(gruppenName, new ArrayList<>(Arrays.asList(personName)),
        new ArrayList<>());
    return repo.save(gruppe);
  }

  /**
   * Erstellt eine neue Gruppe mit uebergebenen Mitglieder.
   *
   * @param gruppenName Name der Gruppe
   * @param mitglieder  Mitglieder der Gruppe
   * @return gibt erstellte Gruppe zurueck
   */
  public Gruppe createGruppe(String gruppenName, List<String> mitglieder) {
    Gruppe gruppe = new Gruppe(gruppenName, new ArrayList<>(mitglieder), new ArrayList<>());
    return repo.save(gruppe);
  }

  /**
   * Fuegt Person in gegebene Gruppe ein.
   *
   * @param gruppenId  Gruppe, in die hinzugefuegt wird
   * @param personName Person, die hinzugefuegt wird
   */
  @Transactional(isolation = Isolation.SERIALIZABLE)
  public Gruppe addPersonZuGruppe(Long gruppenId, String personName) {
    Gruppe gruppe = getGruppe(gruppenId);
    gruppe.addMitglied(personName);
    return repo.save(gruppe);
  }

  /**
   * Fuegt eine Ausgabe einer Gruppe hinzu.
   *
   * @param gruppenId  Id der Gruppe, dem die Ausgabe hinzugefuegt werden soll
   * @param zahler     Person, die den Betrag vorstreckt, also zahlt
   * @param empfaenger Personen, fuer denen ausgelegt wird
   * @param betrag     gesamte ausgegebene Summe
   * @param aktivitaet Aktivitaet fuer die Ausgabe
   * @return Gruppe, dem die Ausgabe hinzugefuegt wurde
   */
  @Transactional(isolation = Isolation.SERIALIZABLE)
  public Gruppe addAusgabezuGruppe(Long gruppenId, String zahler, List<String> empfaenger,
                                   double betrag, String aktivitaet) {
    Gruppe gruppe = getGruppe(gruppenId);
    gruppe.addAusgabe(zahler, empfaenger, betrag, aktivitaet);
    return repo.save(gruppe);
  }

  /**
   * Prueft, ob die angegebene Person in der Gruppe ist und dementsprechend
   * zugreifen darf.
   *
   * @param gruppenId  Id der Gruppe, die aufgerufen wird
   * @param personName Person, die zugreifen moechte
   * @return true, wenn Zugriff erlaubt
   */
  public boolean darfZugreifen(Long gruppenId, String personName) {
    Gruppe gruppe = getGruppe(gruppenId);
    return gruppe.istMitglied(personName);
  }

  /**
   * Holt die Gruppe aus dem Repository und berechnet die benoetigten Transaktionen
   * zum Ausgleich der Ausgaben.
   *
   * @param gruppenId Id der Gruppe
   * @return Liste an notwendigen Transaktionen
   */
  public List<Transaktion> berechneTransaktionen(Long gruppenId) {
    return getGruppe(gruppenId).berechneTransaktionen();
  }

  /**
   * Schliesst die Gruppe.
   *
   * @param gruppenId Id der Gruppe, die geschlossen werden soll
   * @return Gruppe, die geschlossen wird
   */
  @Transactional(isolation = Isolation.SERIALIZABLE)
  public Gruppe schliesseGruppe(Long gruppenId) {
    Gruppe gruppe = getGruppe(gruppenId);
    gruppe.schliesseGruppe();
    return repo.save(gruppe);
  }

  /**
   * Gibt die Gruppen einer Person zurueck.
   *
   * @param personName Person, die Gruppen erfragt.
   * @return Liste an Gruppen
   */
  public List<Gruppe> getGruppenDerPerson(String personName) {
    Optional<List<Gruppe>> optionalGruppen = repo.getGruppenDerPerson(personName);
    if (optionalGruppen.isEmpty()) {
      return List.of();
    }

    return optionalGruppen.get();
  }

  /**
   * Gibt Gruppe aus dem Repo zurueck.
   *
   * @param gruppeId Id der Gruppe
   * @return Gruppe, falls vorhanden
   * @throws GruppeNichtVorhandenException Gruppe kann nicht gefunden werden
   */
  private Gruppe getGruppe(Long gruppeId) {
    Optional<Gruppe> optionalGruppe = repo.findById(gruppeId);
    if (optionalGruppe.isEmpty()) {
      throw new GruppeNichtVorhandenException();
    }
    return optionalGruppe.get();
  }

}
