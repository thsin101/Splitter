package com.jothobe.web;

import com.jothobe.appservice.SplitterService;
import com.jothobe.web.helpers.WithMockOAuth2User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;

@WebMvcTest(WebController.class)
@ContextConfiguration(classes = TestApp.class)
public class ControllerAusgabeTest {

  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe gueltig ist, wird sie hinzugefuegt")
  void test01() throws Exception {
    Ausgabe ausgabe = new Ausgabe(List.of("Sven"), 22.2, "");
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
        .param("gruppenId", "0")
        .param("empfaenger", "Sven")
        .param("betrag", "22.2")
        .param("aktivitaet", "").with(csrf())));

    verify(service).addAusgabezuGruppe(0L, "peter",
        ausgabe.empfaenger(), ausgabe.betrag(), ausgabe.aktivitaet());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe eine Person enthaelt, die nicht in der Gruppe ist, wird sie nicht hinzugefuegt")
  void test02() throws Exception {
    Ausgabe ausgabe = new Ausgabe(List.of("Sven"), 22.2, "");
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(false);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
        .param("gruppenId", "0")
        .param("empfaenger", "Sven")
        .param("betrag", "22.2")
        .param("aktivitaet", "").with(csrf())));

    verify(service, times(0)).addAusgabezuGruppe(0L, "peter",
        ausgabe.empfaenger(), ausgabe.betrag(), ausgabe.aktivitaet());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe einen negativen Betrag hat, wird sie nicht hinzugefuegt")
  void test03() throws Exception {
    Ausgabe ausgabe = new Ausgabe(List.of("Sven"), -22.2, "");
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
        .param("gruppenId", "0")
        .param("empfaenger", "Sven")
        .param("betrag", "-22.2")
        .param("aktivitaet", "").with(csrf())));

    verify(service, times(0)).addAusgabezuGruppe(0L, "peter",
        ausgabe.empfaenger(), ausgabe.betrag(), ausgabe.aktivitaet());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe eine zu lange Beschreibung der Aktivitaet hat, wird sie nicht hinzugefuegt")
  void test04() throws Exception {
    String langeAktivitaet = Stream.generate(() -> "s").limit(61).collect(Collectors.joining());
    Ausgabe ausgabe = new Ausgabe(List.of("Sven"), -22.2, langeAktivitaet);
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
        .param("gruppenId", "0")
        .param("empfaenger", "Sven")
        .param("betrag", "22.2")
        .param("aktivitaet", langeAktivitaet).with(csrf())));

    verify(service, times(0)).addAusgabezuGruppe(0L, "peter",
        ausgabe.empfaenger(), ausgabe.betrag(), ausgabe.aktivitaet());
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe gueltig ist, wird kein Fehler an die Detailseite geleitet")
  void test05() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
            .param("gruppenId", "0")
            .param("empfaenger", "Sven")
            .param("betrag", "22.2")
            .param("aktivitaet", "").with(csrf())))
        .andExpect(flash().attributeCount(0));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe eine Person enthaelt, die nicht in der Gruppe ist, wird ein Fehler und Eingabe an die Detailseite geleitet")
  void test06() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(false);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
            .param("gruppenId", "0")
            .param("empfaenger", "Sven")
            .param("betrag", "22.2")
            .param("aktivitaet", "").with(csrf())))

        .andExpect(flash().attributeCount(2));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe einen negativen Betrag hat, wird ein Fehler und Eingabe an die Detailseite geleitet")
  void test07() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
            .param("gruppenId", "0")
            .param("empfaenger", "Sven")
            .param("betrag", "-22.2")
            .param("aktivitaet", "").with(csrf())))

        .andExpect(flash().attributeCount(2));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Wenn eine Ausgabe einen zu lange Beschreibung der Aktivitaet hat, wird ein Fehler und Eingabe an die Detailseite geleitet")
  void test08() throws Exception {
    String langeAktivitaet = Stream.generate(() -> "s").limit(61).collect(Collectors.joining());
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.darfZugreifen(0L, "Sven")).thenReturn(true);

    mvc.perform((post("/splitter/gruppe/addAusgabe")
            .param("gruppenId", "0")
            .param("empfaenger", "Sven")
            .param("betrag", "-22.2")
            .param("aktivitaet", langeAktivitaet).with(csrf())))

        .andExpect(flash().attributeCount(2));
  }

}
