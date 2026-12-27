package com.jothobe.web;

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

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(WebController.class)
@ContextConfiguration(classes = TestApp.class)
public class ControllerTransaktionenTest {
  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Transaktionen wird nicht abgerufen, wenn Person keinen Zugriff hat")
  void test01() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));

    mvc.perform(get("/splitter/gruppe/transaktionen").param("gruppenId", "0"));

    verify(service, times(0)).berechneTransaktionen(0L);
  }
  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Transaktionen werden nicht angezeigt, wenn Person keinen zugriff hat")
  void test02() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(false);
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));

    mvc.perform(get("/splitter/gruppe/transaktionen").param("gruppenId", "0"))
        .andExpect(view().name("error"));
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Transaktionen wird abgerufen, wenn Person Zugriff hat")
  void test03() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));

    mvc.perform(get("/splitter/gruppe/transaktionen").param("gruppenId", "0"));

    verify(service).berechneTransaktionen(0L);
  }

  @Test
  @WithMockOAuth2User(login = "peter")
  @DisplayName("Transaktionen wird angezeigt, wenn Person Zugriff hat")
  void test04() throws Exception {
    when(service.darfZugreifen(0L, "peter")).thenReturn(true);
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));

    mvc.perform(get("/splitter/gruppe/transaktionen").param("gruppenId", "0"))
        .andExpect(view().name("transaktionenDerGruppe"));
  }


}
