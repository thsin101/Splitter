package com.jothobe.web;

import com.jothobe.appservice.GruppeNichtVorhandenException;
import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Transaktion;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;

@Controller
public class WebController {

  private final SplitterService service;

  public WebController(SplitterService service) {
    this.service = service;
  }

  /**
   * Zeigt alle Informationen der Startseite an.
   *
   * @param model Model zum Speichern der Gruppen einer Person, um sie darzustellen
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenName Name der Gruppe, die hinzugefuegt werden soll
   * @param bindingResult Objekt, das zum Darstellen der Errors dient
   * @return index-HTML, das die Startseite darstellt
   */
  @GetMapping("/splitter")
  public String index(Model model, OAuth2AuthenticationToken user, @ModelAttribute("gruppenName") GruppenName gruppenName,
                      BindingResult bindingResult) {
    checkErrors(model, bindingResult);
    List<Gruppe> gruppenDerPerson = service.getGruppenDerPerson(user.getPrincipal().getAttribute("login"));
    model.addAttribute("gruppen", gruppenDerPerson);
    return "index";
  }

  /**
   * Ueberprueft, ob bei der Eingabe im Formular Error durch falsche Eingaben.
   * auftreten und zeigt diese am Formular an.
   *
   * @param model Model, in der die errors gespeichert werden
   * @param bindingResult Objekt, das zum Darstellen der Errors dient
   */
  private static void checkErrors(Model model, BindingResult bindingResult) {
    if (model.containsAttribute("errors")) {
      for(ObjectError error : ((List<ObjectError>) model.asMap().get("errors"))){
        bindingResult.addError(error);
      }
    }
  }

  /**
   * Nimmt die Eingabe zum Erstellen einer neuen Gruppe entgegen und prueft sie auf Fehler.
   * Existiert kein Fehler, wird die Gruppe erzeugt.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenName Name der Gruppe, die hinzugefuegt werden soll
   * @param bindingResult Objekt, das zum Erkennen der Errors dient
   * @param redirectAttributes Attribute zum Speichern der Errors nach einem Redirect
   * @return index-HTML, das durch ein redirect aufgerufen wird
   */
  @PostMapping("/splitter")
  public String addGruppe(OAuth2AuthenticationToken user, @Valid GruppenName gruppenName,
                          BindingResult bindingResult, RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("errors", bindingResult.getAllErrors());
      redirectAttributes.addFlashAttribute("gruppenName", gruppenName);
      return "redirect:/splitter";
    }

    service.createGruppe(user.getPrincipal().getAttribute("login"), gruppenName.name());
    return "redirect:/splitter";
  }

  /**
   * Zeigt die Detailseite einer Gruppe.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenId Id der Gruppe
   * @param model Model zum Speichern der Gruppe, um sie darzustellen
   * @return gruppeDetails-HTML, das die DetailsSeite einer Gruppe anzeigt
   */
  @GetMapping("/splitter/gruppe")
  public String showGruppeDetails(OAuth2AuthenticationToken user, Long gruppenId, Model model,
                                  @ModelAttribute("gitHubName") GitHubName gitHubName,@ModelAttribute("ausgabe") Ausgabe ausgabe,
                                  BindingResult bindingResult) {
    pruefeZugriff(gruppenId, user.getPrincipal().getAttribute("login"));
    checkErrors(model, bindingResult);
    Gruppe gruppeDerPerson = service.getGruppeById(gruppenId);
    model.addAttribute("gruppe", gruppeDerPerson);
    model.addAttribute("user", user.getPrincipal().getAttribute("login"));
    return "gruppeDetails";
  }

  /**
   * Zeigt die Transaktionen einer Gruppe.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenId Id der Gruppe
   * @param model Model zum Speichern der Transaktionen, um sie darzustellen
   * @return transaktionenDerGruppe-HTML, das die Transaktionen anzeigt
   */
  @GetMapping("/splitter/gruppe/transaktionen")
  public String getTransaktionen(OAuth2AuthenticationToken user, Long gruppenId, Model model) {
    pruefeZugriff(gruppenId, user.getPrincipal().getAttribute("login"));
    Gruppe gruppe = service.getGruppeById(gruppenId);
    List<Transaktion> transaktionen = service.berechneTransaktionen(gruppenId);
    model.addAttribute("transaktionen", transaktionen);
    model.addAttribute("gruppe", gruppe);
    model.addAttribute("user", user.getPrincipal().getAttribute("login"));
    return "transaktionenDerGruppe";
  }

  /**
   * Nimmt die Eingabe zum Hinzufuegen einer Person in eine Gruppe entgegen und prueft sie auf Fehler.
   * Existiert kein Fehler, wird die Person hinzugefuegt.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenId Id der Gruppe
   * @param gitHubName Name der neuen Person
   * @param bindingResult Objekt, das zum Erkennen der Errors dient
   * @param redirectAttributes Attribute zum Speichern der Errors nach einem Redirect
   * @return gruppeDetails-HTML, das durch ein redirect aufgerufen wird
   */
  @PostMapping("/splitter/gruppe/addMitglied")
  public String addMitglied(OAuth2AuthenticationToken user, Long gruppenId, @Valid GitHubName gitHubName,
                            BindingResult bindingResult, RedirectAttributes redirectAttributes) {
    pruefeZugriff(gruppenId, user.getPrincipal().getAttribute("login"));
    if (service.darfZugreifen(gruppenId, gitHubName.name())) {
      bindingResult.addError(new FieldError("gitHubName","name","Person ist bereits Mitglied"));
    }
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("errors", bindingResult.getAllErrors());
      return "redirect:/splitter/gruppe?gruppenId="+ gruppenId;
    }
    service.addPersonZuGruppe(gruppenId,gitHubName.name());
    return "redirect:/splitter/gruppe?gruppenId="+ gruppenId;
  }

  /**
   * Nimmt die Eingabe zum Erstellen einer Ausgabe entgegen und prueft sie auf Fehler.
   * Existiert kein Fehler, wird die Ausgabe zur Gruppe hinzugefuegt.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenId Id der Gruppe
   * @param ausgabe Neue Ausgabe
   * @param bindingResult Objekt, das zum Erkennen der Errors dient
   * @param redirectAttributes Attribute zum Speichern der Errors nach einem Redirect
   * @return gruppeDetails-HTML, das durch ein redirect aufgerufen wird
   */
  @PostMapping("/splitter/gruppe/addAusgabe")
  public String addAusgabe(OAuth2AuthenticationToken user, Long gruppenId, @Valid Ausgabe ausgabe,
                           BindingResult bindingResult, RedirectAttributes redirectAttributes) {
    pruefeZugriff(gruppenId, user.getPrincipal().getAttribute("login"));
    pruefeEmpfaenger(gruppenId, ausgabe, bindingResult);
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("errors", bindingResult.getAllErrors());
      redirectAttributes.addFlashAttribute("ausgabe", ausgabe);
      return "redirect:/splitter/gruppe?gruppenId="+ gruppenId;
    }

    service.addAusgabezuGruppe(gruppenId, user.getPrincipal().getAttribute("login"),
         ausgabe.empfaenger(), ausgabe.betrag(), ausgabe.aktivitaet());
    return "redirect:/splitter/gruppe?gruppenId="+ gruppenId;
  }

  /**
   * Nimmt die Eingabe zum Schliessen einer Gruppe entgegen.
   *
   * @param user GitHub-User, der die Seite besucht
   * @param gruppenId Id der Gruppe
   * @return gruppeDetails-HTML, das durch ein redirect aufgerufen wird
   */
  @PostMapping("/splitter/gruppe/schliessen")
  public String gruppeSchliessen(OAuth2AuthenticationToken user, Long gruppenId){
    pruefeZugriff(gruppenId, user.getPrincipal().getAttribute("login"));
    service.schliesseGruppe(gruppenId);
    return "redirect:/splitter/gruppe?gruppenId="+ gruppenId;
  }

  /**
   * Prueft, ob die Empfaenger in der Ausgabe zur Gruppe gehoeren.
   *
   * @param gruppenId Id der Gruppe
   * @param ausgabe Ausgabe, die ueberprueft werden soll
   * @param bindingResult Objekt zum Speichern der Errors
   */
  private void pruefeEmpfaenger(Long gruppenId, Ausgabe ausgabe, BindingResult bindingResult) {
    for (String person : ausgabe.empfaenger()) {
      if (!istmitglied(gruppenId,person)) {
        bindingResult.addError(new FieldError("ausgabe","empfaenger","Die Empfaenger sind inkorrekt"));
        break;
      }
    }
  }

  /**
   * Prueft, ob eine Person beim Abruf der Gruppe dazu berechtigt ist.
   * Die Bedingung ist, dass die Person selbst in der Gruppe ist.
   *
   * @param gruppenId Id der Gruppe, die aufgerufen werden soll
   * @param personName Person, die die Gruppe abruft
   * @throws GruppeNichtVorhandenException Gruppe ist nicht vorhanden
   * (Zwar kann die Gruppe existieren, aber die unberechtigte Person wird es nicht wissen)
   */
  private void pruefeZugriff(Long gruppenId, String personName) {
    if(!istmitglied(gruppenId,personName)) {
      throw new GruppeNichtVorhandenException();
    }
  }

  /**
   * Prueft, ob die Person Mitglied der Gruppe ist.
   *
   * @param gruppenId Id der Gruppe
   * @param personName Person, die ueberprueft werden soll
   * @return
   */
  private boolean istmitglied(Long gruppenId, String personName){
    return service.darfZugreifen(gruppenId, personName);
  }
}
