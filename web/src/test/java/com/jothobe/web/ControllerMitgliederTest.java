package com.jothobe.web;

import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.KeineNeuenMitgliederException;
import com.jothobe.web.helpers.WithMockOAuth2User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebController.class)
@ContextConfiguration(classes = TestApp.class)
public class ControllerMitgliederTest {

  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Personen mit zu langem GitHubName wird die Person nicht hinzugefuegt")
  void test01() throws Exception {
    String falscherName = "qwertzuiopqwertzuiopqwertzuiopqwertzuiop";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",falscherName).param("gruppenId","0").with(csrf()));
    verify(service,times(0)).addPersonZuGruppe(0L,falscherName);
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Personen mit Leerzeichen im Namen wird die Person nicht hinzugefuegt")
  void test02() throws Exception {
    String falscherName = " ";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",falscherName).param("gruppenId","0").with(csrf()));
    verify(service,times(0)).addPersonZuGruppe(0L,falscherName);

  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Personen mit gueltigem Namen wird die Person hinzugefuegt")
  void test03() throws Exception {
    String gueltigerName = "Guenther";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, gueltigerName)).thenReturn(false);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",gueltigerName).param("gruppenId","0").with(csrf()));

    verify(service).addPersonZuGruppe(0L,gueltigerName);
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Mitgliedern der Gruppe wird die Person nicht erneut hinzugefuegt")
  void test04() throws Exception {
    String mitgliedDerGruppe = "peter";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",mitgliedDerGruppe).param("gruppenId","0").with(csrf()));

    verify(service,times(0)).addPersonZuGruppe(0L,mitgliedDerGruppe);
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Personen mit gueltigem Namen wird auf die Detailansicht weitergeleitet")
  void test05() throws Exception {
    String gueltigerName = "Guenther";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, gueltigerName)).thenReturn(false);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",gueltigerName).param("gruppenId","0")
        .with(csrf())).andExpect(redirectedUrl("/splitter/gruppe?gruppenId=0"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Mitglied aus Gruppe wird auf die Detailansicht weitergeleitet")
  void test06() throws Exception {
    String mitgliedDerGruppe = "peter";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",mitgliedDerGruppe).param("gruppenId","0")
        .with(csrf())).andExpect(redirectedUrl("/splitter/gruppe?gruppenId=0"));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Personen mit falschem Namen werden Fehler an Detailansicht Model weitergeleitet")
  void test07() throws Exception {
    String falscherName = "--";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",falscherName).param("gruppenId","0")
        .with(csrf())).andExpect(flash().attributeCount(1));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Beim Hinzufuegen von Mitglied aus Gruppe werden Fehler an Detailansicht Model weitergeleitet")
  void test08() throws Exception {
    String mitgliedDerGruppe = "peter";
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName",mitgliedDerGruppe).param("gruppenId","0")
        .with(csrf())).andExpect(flash().attributeCount(1));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Person kein Mitglied ist, kann sie keine Personen hinzufuegen")
  void test09() throws Exception {
    String gueltigerName = "sven";
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);

    mvc.perform(post("/splitter/gruppe/addMitglied").param("gitHubName", gueltigerName).param("gruppenId","0").with(csrf()))
        .andExpect(view().name("error"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Aufruf Fehlerseite zeigt KeineNeuenMitgliederException an, falls Ausgabe vorhanden")
  void test10() throws Exception {

    KeineNeuenMitgliederException exception = new KeineNeuenMitgliederException();
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.addPersonZuGruppe(0L,"Sven")).thenThrow(exception);
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gruppenId", "0")
            .param("gitHubName", "Sven").with(csrf()))
        .andExpect(model().attribute("error",exception.getMessage()));
  }
}
