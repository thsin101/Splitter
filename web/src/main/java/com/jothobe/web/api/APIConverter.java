package com.jothobe.web.api;

import com.jothobe.domain.Ausgabe;
import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Person;
import com.jothobe.domain.Transaktion;
import com.jothobe.web.api.datenobjekte.APIAuslage;
import com.jothobe.web.api.datenobjekte.APIGruppe;
import com.jothobe.web.api.datenobjekte.APIGruppeDetails;
import com.jothobe.web.api.datenobjekte.APIAusgleich;

import java.util.List;
import java.util.stream.Collectors;

public class APIConverter {

  /**
   * Konvertiert das ein einziges Domain-Objekt Gruppe in das gewuenschte Objekt APIGruppeDetails der API-Rueckgabe.
   *
   * @param gruppe gruppe, die konvertiert werden soll
   * @return APIGruppeDetails, das die API zuruecksendet
   */
  protected static APIGruppeDetails convertGruppeToAPIGruppeDetails(Gruppe gruppe) {
    return new APIGruppeDetails(String.valueOf(gruppe.getId()),
        gruppe.getName(),
        convertPersonenToString(gruppe.getMitglieder()),
        gruppe.getGeschlossen(),
        convertAusgabenToAPIAuslagen(gruppe.getAusgaben()));
  }

  /**
   * Konvertiert das Domain-Objekt Ausgabe in das gewuenschte Objekt APIAuslage der API-Rueckgabe.
   *
   * @param ausgaben ausgaben, die konvertiert werden sollen
   * @return List<APIAuslage> fuer das Erstellen des Objekts APIGruppeDetails
   */
  private static List<APIAuslage> convertAusgabenToAPIAuslagen(List<Ausgabe> ausgaben) {
    return ausgaben.stream().map(ausgabe -> new APIAuslage(ausgabe.aktivitaet(),
            ausgabe.zahler().name(),
            ausgabe.centBetrag(),
            convertPersonenToString(ausgabe.empfaenger())))
        .collect(Collectors.toList());
  }

  /**
   * Konvertiert eine Liste vom Domain-Objekt Gruppe in das gewuenschte Objekt APIGruppe der API-Rueckgabe.
   * in das gewuenschte Objekt APIGruppe der API-Rueckgabe.
   *
   * @param gruppen gruppen, die konvertiert werden sollen
   * @return List<APIGruppe>, das die API zuruecksendet
   */
  protected static List<APIGruppe> convertGruppenToAPIGruppen(List<Gruppe> gruppen) {
    return gruppen.stream()
        .map(gruppe -> new APIGruppe(gruppe.getId().toString(), gruppe.getName(), convertPersonenToString(gruppe.getMitglieder())))
        .collect(Collectors.toList());
  }

  /**
   * Konvertiert Liste von Transaktionen in das gewuenschte Objekt APIAusgleich der API-Rueckgabe.
   *
   * @param transaktionen transaktionen, die konvertiert werden sollen
   * @return List<APIAusgleich>, das die API zuruecksendet
   */
  protected static List<APIAusgleich> convertTransaktionenToAPIAusgleich(List<Transaktion> transaktionen) {
    return transaktionen.stream()
        .map(transkation -> new APIAusgleich(transkation.zahler(),
            transkation.empfaenger(),
            transkation.centBetrag()))
        .collect(Collectors.toList());
  }

  /**
   * Konvertiert eine Liste vom Domain-Objekt Person in das gewuenschte Objekt String der API-Rueckgabe.
   *
   * @param personen personen, die konvertiert werden sollen
   * @return List<String> fuer das Erstellen von API-Objekten
   */
  private static List<String> convertPersonenToString(List<Person> personen) {
    return personen.stream()
        .map(Person::name)
        .collect(Collectors.toList());
  }

}
