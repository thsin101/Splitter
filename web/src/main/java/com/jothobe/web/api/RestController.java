package com.jothobe.web.api;

import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Transaktion;
import com.jothobe.web.GitHubName;
import com.jothobe.web.api.datenobjekte.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("api")
public class RestController {

  SplitterService service;

  public RestController(SplitterService service) {
    this.service = service;
  }

  /**
   * Gibt die Gruppen der Person zurueck.
   *
   * @param gitHubLogin Name der Person, deren Gruppe zurueckgegeben werden soll
   * @return Gruppen, in denen die Person ist und Status-Code
   */
  @GetMapping ("/user/{GITHUB-LOGIN}/gruppen")
  public ResponseEntity<List<APIGruppe>> zeigeGruppenDerPerson(@PathVariable("GITHUB-LOGIN") GitHubName gitHubLogin) {
    if(!isValidObject(gitHubLogin)) {
      return new ResponseEntity<>(List.of(), HttpStatus.OK);
    }

    List<Gruppe> gruppenDerPerson = service.getGruppenDerPerson(gitHubLogin.name());
    return new ResponseEntity<>(APIConverter.convertGruppenToAPIGruppen(gruppenDerPerson), HttpStatus.OK);
  }

  /**
   * Gibt die Details einer Gruppe zurueck.
   *
   * @param id gruppenId, dessen Details angezeigt werden sollen
   * @return Gruppe der Details und Status-Code
   */
  @GetMapping ("gruppen/{ID}")
  public ResponseEntity<APIGruppeDetails> zeigeGruppenDetails(@PathVariable("ID") String id) {
    if(!isValidId(id)) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    Gruppe gruppe = service.getGruppeById(Long.valueOf(id));

    return new ResponseEntity<>(APIConverter.convertGruppeToAPIGruppeDetails(gruppe), HttpStatus.OK);
  }
  /**
   * Gibt die benoetigten Ausgleiche einer Gruppe zurueck.
   *
   * @param id gruppenId, dessen Ausgleiche zurueckgegeben werden soll
   * @return Ausgleiche der Gruppe und Status-Code
   */
  @GetMapping ("gruppen/{ID}/ausgleich")
  public ResponseEntity<List<APIAusgleich>> zeigeAusgleich(@PathVariable("ID") String id) {
    if(!isValidId(id)) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    List<Transaktion> transaktionen = service.berechneTransaktionen(Long.valueOf(id));
    return new ResponseEntity<>(APIConverter.convertTransaktionenToAPIAusgleich(transaktionen), HttpStatus.OK);
  }

  /**
   * Nimmt die Eingabe zum Erstellen einer neuen Gruppe entgegen und prueft sie auf Fehler.
   * Existiert kein Fehler, wird die Auslage erzeugt.
   *
   * @param neueGruppe enthaelt die Daten zum Erstellen einer Gruppe
   * @param bindingResult ueberprueft, ob die Eingabe Fehler enthaelt
   * @return Status-Code, ob Gruppe hinzugefuegt werden konnte und gruppenId
   */
  @PostMapping("gruppen")
  public ResponseEntity<Long> neueGruppe(@RequestBody @Valid APINeueGruppe neueGruppe, BindingResult bindingResult) {
    if(bindingResult.hasErrors()) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
    Gruppe erstellteGruppe = service.createGruppe(neueGruppe.name(), neueGruppe.personen());
    return new ResponseEntity<>(erstellteGruppe.getId(), HttpStatus.CREATED);

  }
  /**
   * Nimmt die Eingabe zum Erstellen einer neuen Auslage entgegen und prueft sie auf Fehler.
   * Existiert kein Fehler, wird die Auslage erzeugt.
   *
   * @param id gruppenId, zu der die Auslage hinzugefuegt werden soll
   * @param auslage enthaelt die Daten zum Erstellen einer Auslage
   * @param bindingResult ueberprueft, ob die Eingabe Fehler enthaelt
   * @return Status-Code, ob Auslage hinzugefuegt werden konnte
   */
  @PostMapping ("gruppen/{ID}/auslagen")
  public ResponseEntity<HttpStatus> neueAuslage(@PathVariable("ID") String id, @RequestBody @Valid APIAuslage auslage,
                                                BindingResult bindingResult) {
    if(!isValidId(id)) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    if(bindingResult.hasErrors()) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

    Gruppe gruppe = service.getGruppeById(Long.valueOf(id));

    if(gruppe.getGeschlossen()) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);

    }
    service.addAusgabezuGruppe(gruppe.getId(), auslage.glaeubiger(), auslage.schuldner(), auslage.cent()/100.0, auslage.glaeubiger());
    return new ResponseEntity<>(HttpStatus.CREATED);
  }
  /**
   * Nimmt die Id der Gruppe entegegen, die geschlossen werden soll.
   *
   * @param id gruppenId, die geschlossen werden soll
   * @return Status-Code, ob Gruppe geschlossen wurde
   */
  @PostMapping ("gruppen/{ID}/schliessen")
  public ResponseEntity<HttpStatus> schliesseGruppe(@PathVariable("ID") String id) {
    if(!isValidId(id)) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    service.schliesseGruppe(Long.valueOf(id));
    return new ResponseEntity<>(HttpStatus.OK);
  }

  /**
   * Nimmt eine Id entgegen und prueft, ob sie nur aus Zahlen besteht.
   *
   * @param id Id, die geprueft werden soll
   * @return true, wenn Id nur aus Zahlen besteht.
   */
  boolean isValidId(String id) {
    return id != null && id.matches("[0-9]+");
  }

  /**
   * Prueft, ob ein Objekt seinem Pattern entspricht.
   *
   * @param object Objekt, dessen Pattern ueberpreuft wird
   * @return true, wenn Pattern entspricht
   */
  boolean isValidObject(Object object) {
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    var violations = validator.validate(object);
    return violations.isEmpty();
  }
}
