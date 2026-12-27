package com.jothobe.web;

import com.jothobe.appservice.GruppeNichtVorhandenException;
import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.Gruppe;
import com.jothobe.web.helpers.WithMockOAuth2User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(WebController.class)
@ContextConfiguration(classes = TestApp.class)
public class ControllerTest {


  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;


  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Startseite wird abgerufen")
  void test01() throws Exception {
    mvc.perform(get("/splitter")).andExpect(status().isOk());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Startseite zeigt Gruppen an")
  void test02() throws Exception {
    List<Gruppe> gruppen = List.of(mock(Gruppe.class));
    when(service.getGruppenDerPerson("peter")).thenReturn(gruppen);
    mvc.perform(get("/splitter")).andExpect(model().attribute("gruppen", gruppen));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Gruppen koennen erstellt werden")
  void test03() throws Exception {
    mvc.perform(post("/splitter").param("gruppenName","name").with(csrf()));

    verify(service).createGruppe("peter", "name");
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Redirect nach erstellen von Gruppe")
  void test04() throws Exception {
    mvc.perform(post("/splitter").param("gruppenName","name").with(csrf()))
        .andExpect(redirectedUrl("/splitter"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Bei zu langen Namen wird die Gruppe nicht erstellt")
  void test05() throws Exception {
    mvc.perform(post("/splitter").param("gruppenName","1234567890123456789012345678901").with(csrf()));

    verify(service,times(0)).createGruppe(anyString(),anyString());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Bei leeren Namen wird die Gruppe nicht erstellt")
  void test06() throws Exception {
    mvc.perform(post("/splitter").param("gruppenName"," ").with(csrf()));

    verify(service,times(0)).createGruppe(anyString(),anyString());
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Aufruf Detailsansicht Gruppe, falls existent")
  void test07() throws Exception {
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(get("/splitter/gruppe?gruppenId=0"))
        .andExpect(view().name("gruppeDetails"));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Detailseite enthaelt richtige Gruppe")
  void test08() throws Exception {
    Gruppe gruppe = mock(Gruppe.class);
    when(service.getGruppeById(0L)).thenReturn(gruppe);
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(get("/splitter/gruppe?gruppenId=0"))
        .andExpect(model().attribute("gruppe", gruppe));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Aufruf Fehlerseite, falls Gruppe nicht existent")
  void test09() throws Exception {
    when(service.getGruppeById(0L)).thenThrow(new GruppeNichtVorhandenException());
    mvc.perform(get("/splitter/gruppe?gruppenId=0"))
        .andExpect(view().name("error"));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Aufruf Fehlerseite zeigt GruppeNichtVorhandenException an, falls geworfen wird")
  void test10() throws Exception {
    GruppeNichtVorhandenException exception = new GruppeNichtVorhandenException();
    when(service.getGruppeById(0L)).thenThrow(exception);
    mvc.perform(get("/splitter/gruppe?gruppenId=0"))
        .andExpect(model().attribute("error",exception.getMessage()));
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Person, die nicht in Gruppe ist, kann die Detailseite nicht aufrufen")
  void test11() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);

    mvc.perform(get("/splitter/gruppe?gruppenId=0"))
        .andExpect(view().name("error"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Gruppe kann nicht von unautorisierten Personen geschlossen werden")
  void test12() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);

    mvc.perform(post("/splitter/gruppe/schliessen").param("gruppenId", "0").with(csrf()));

    verify(service, times(0)).schliesseGruppe(0L);
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Nach Versuch zu schliessen der Gruppe ohne Zugriff wird man auf die Detailseite weitergeleitet")
  void test13() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);

    mvc.perform(post("/splitter/gruppe/schliessen").param("gruppenId", "0").with(csrf()))
        .andExpect(view().name("error"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Gruppe kann von autorisierten Personen geschlossen werden")
  void test14() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(post("/splitter/gruppe/schliessen").param("gruppenId", "0").with(csrf()));

    verify(service).schliesseGruppe(0L);
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Nach Schliessen der Gruppe wird man auf die Detailseite weitergeleitet")
  void test15() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);

    mvc.perform(post("/splitter/gruppe/schliessen").param("gruppenId", "0").with(csrf()))
        .andExpect(redirectedUrl("/splitter/gruppe?gruppenId=0"));
  }
}
