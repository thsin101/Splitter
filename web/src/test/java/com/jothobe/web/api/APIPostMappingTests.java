package com.jothobe.web.api;

import com.jothobe.appservice.GruppeNichtVorhandenException;
import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.Gruppe;
import com.jothobe.web.TestApp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;


import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@WebMvcTest(RestController.class)
@ContextConfiguration(classes = TestApp.class)
@AutoConfigureMockMvc(addFilters = false)
public class APIPostMappingTests {
  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @DisplayName("Erstellen einer korrekten Gruppe liefert Id und Status-Code 201")
  void test01() throws Exception {
    when(service.createGruppe(anyString(), anyList())).thenReturn(new Gruppe(1L,
        "Gruppenname",
        List.of("Mick", "Keith"),
        List.of()));

    MvcResult mvcResult = mvc.perform(post("/api/gruppen")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\" : \"Gruppenname\", \"personen\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isCreated()).andReturn();

    assertThat(mvcResult.getResponse().getContentAsString()).contains("1");
  }

  @Test
  @DisplayName("Erstellen einer korrekten Gruppe ruft Service auf")
  void test02() throws Exception {
    when(service.createGruppe(anyString(), anyList())).thenReturn(new Gruppe(1L,
        "Gruppenname",
        List.of("Mick", "Keith"),
        List.of()));

   mvc.perform(post("/api/gruppen")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\" : \"Gruppenname\", \"personen\" : [\"Mick\", \"Keith\"]}"));


    verify(service).createGruppe("Gruppenname", List.of("Mick", "Keith"));
  }

  @Test
  @DisplayName("Erstellen einer ungueltigen Gruppe gibt Status-Code 400 zurueck")
  void test03() throws Exception {


    mvc.perform(post("/api/gruppen")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\" : \"Gruppenname\", \"personen\" : [\"--Mick\", \"Keith\"]}"))
        .andExpect(status().isBadRequest());

  }

  @Test
  @DisplayName("Falsche Strukturierung der JSON liefer Status-Code 400")
  void test04() throws Exception {


    mvc.perform(post("/api/gruppen")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"personen\" : \"Gruppenname\", \"name\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isBadRequest());

  }

  @Test
  @DisplayName("Falsche Strukturierung der JSON ruft nicht Service auf")
  void test05() throws Exception {


    mvc.perform(post("/api/gruppen")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"personen\" : \"Gruppenname\", \"name\" : [\"Mick\", \"Keith\"]}"));

    verify(service, times(0)).createGruppe(anyString(), anyList());

  }

  @Test
  @DisplayName("Erstellen einer ungueltigen Gruppe ruft Service nicht auf")
  void test06() throws Exception {


    mvc.perform(post("/api/gruppen")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\" : \"Gruppenname\", \"personen\" : [\"--Mick\", \"Keith\"]}"));

    verify(service, times(0)).createGruppe(anyString(), anyList());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage gibt Status-Code 201 zurueck")
  void test08() throws Exception {
    when(service.getGruppeById(0L)).thenReturn(mock(Gruppe.class));

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "0")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isCreated());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppe geschlossen, gibt Status-Code 409 zurueck")
  void test09() throws Exception {
    Gruppe gruppe = mock(Gruppe.class);
    when(service.getGruppeById(0L)).thenReturn(gruppe);
    when(gruppe.getGeschlossen()).thenReturn(true);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "0")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isConflict());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppenid nicht gueltig ist, gibt Status-Code 404 zurueck")
  void test10() throws Exception {


    mvc.perform(post("/api/gruppen/{ID}/auslagen", "-20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isNotFound());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppe nicht vorhanden, gibt Status-Code 404 zurueck")
  void test11() throws Exception {
    when(service.getGruppeById(20L)).thenThrow(GruppeNichtVorhandenException.class);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isNotFound());

  }

  @Test
  @DisplayName("Erstellen einer Auslage mit fehlerhafter JSON gibt Status-Code 400 zurueck")
  void test12() throws Exception {
    when(service.getGruppeById(20L)).thenThrow(GruppeNichtVorhandenException.class);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"FEHLER\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"))
        .andExpect(status().isBadRequest());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppe geschlossen, ruft Service nicht auf")
  void test13() throws Exception {
    Gruppe gruppe = mock(Gruppe.class);
    when(service.getGruppeById(0L)).thenReturn(gruppe);
    when(gruppe.getGeschlossen()).thenReturn(true);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "0")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"));

    verify(service, times(0)).addAusgabezuGruppe(anyLong(), anyString(), anyList(), anyDouble(), anyString());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppenid nicht gueltig ist, ruft Service nicht auf")
  void test14() throws Exception {


    mvc.perform(post("/api/gruppen/{ID}/auslagen", "-20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"));

    verify(service, times(0)).addAusgabezuGruppe(anyLong(), anyString(), anyList(), anyDouble(), anyString());

  }

  @Test
  @DisplayName("Erstellen einer korrekten Auslage, wobei Gruppe nicht vorhanden, ruft Service nicht auf")
  void test15() throws Exception {
    when(service.getGruppeById(20L)).thenThrow(GruppeNichtVorhandenException.class);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"glaeubiger\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"));

    verify(service, times(0)).addAusgabezuGruppe(anyLong(), anyString(), anyList(), anyDouble(), anyString());

  }

  @Test
  @DisplayName("Erstellen einer Auslage mit fehlerhafter JSON ruft Service nicht auf")
  void test16() throws Exception {
    when(service.getGruppeById(20L)).thenThrow(GruppeNichtVorhandenException.class);

    mvc.perform(post("/api/gruppen/{ID}/auslagen", "20")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"grund\" : \"Springen\",\"FEHLER\" : \"Keith\", \"cent\" : 2599, \"schuldner\" : [\"Mick\", \"Keith\"]}"));

    verify(service, times(0)).addAusgabezuGruppe(anyLong(), anyString(), anyList(), anyDouble(), anyString());

  }

  @Test
  @DisplayName("Schliessen einer Gruppe gibt Status-Code 200")
  void test17() throws Exception {

    mvc.perform(post("/api/gruppen/{ID}/schliessen","20")).andExpect(status().isOk());

  }

  @Test
  @DisplayName("Schliessen einer Gruppe, wobei Gruppenid nicht gueltig ist, gibt Status-Code 404")
  void test18() throws Exception {

    mvc.perform(post("/api/gruppen/{ID}/schliessen","-20")).andExpect(status().isNotFound());

  }

  @Test
  @DisplayName("Schliessen einer Gruppe, wobei Gruppenid nicht vorhanden, gibt Status-Code 404")
  void test19() throws Exception {
    when(service.schliesseGruppe(20L)).thenThrow(GruppeNichtVorhandenException.class);

    mvc.perform(post("/api/gruppen/{ID}/schliessen","20")).andExpect(status().isNotFound());

  }
}
