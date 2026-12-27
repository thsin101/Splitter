package com.jothobe.web.api;

import com.jothobe.appservice.SplitterService;
import com.jothobe.domain.Gruppe;
import com.jothobe.domain.Transaktion;
import com.jothobe.web.TestApp;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestController.class)
@ContextConfiguration(classes = TestApp.class)
@AutoConfigureMockMvc(addFilters = false)
public class APIGetMappingTests {

  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @DisplayName("Abruf Gruppen der Person mit gueltigem Login liefert die Gruppen und Status-Code 200")
  void test01() throws Exception {
    Gruppe gruppe = new Gruppe("GruppenName", List.of("Peter","Ben"), List.of());
    List<Gruppe> gruppen = List.of(gruppe);
    when(service.getGruppenDerPerson("Peter")).thenReturn(gruppen);

    MvcResult mvcResult = mvc.perform(get("/api/user/{GITHUB-LOGIN}/gruppen", "Peter"))
        .andExpect(status().isOk()).andReturn();
    assertThat(mvcResult.getResponse().getContentAsString())
        .isEqualTo("[{\"gruppe\":\"-1\",\"name\":\"GruppenName\",\"personen\":[\"Peter\",\"Ben\"]}]");
  }

  @Test
  @DisplayName("Abruf Gruppen der Person mit ungueltigem Login liefert keine Gruppe und Status-Code 200")
  void test02() throws Exception {

    MvcResult mvcResult = mvc.perform(get("/api/user/{GUTHUB-LOGIN}/gruppen", " ")).
        andExpect(status().isOk()).andReturn();

    assertThat(mvcResult.getResponse().getContentAsString()).isEqualTo("[]");
  }

  @Test
  @DisplayName("Abruf GruppenDetails mit gueltiger Id liefert GruppenDetails und Status-Code 200")
  void test03() throws Exception {
    Gruppe gruppe = new Gruppe(0L,"GruppenName", List.of("Peter", "Ben"), List.of());
    when(service.getGruppeById(0L)).thenReturn(gruppe);

    MvcResult mvcResult = mvc.perform(get("/api/gruppen/{ID}", "0")).
        andExpect(status().isOk()).andReturn();

    assertThat(mvcResult.getResponse().getContentAsString())
        .isEqualTo("{\"gruppe\":\"0\",\"name\":\"GruppenName\",\"personen\":[\"Peter\",\"Ben\"],\"geschlossen\":false,\"ausgaben\":[]}");
  }

  @Test
  @DisplayName("Abruf GruppenDetails mit ungueltiger Id liefert Status-Code 404")
  void test04() throws Exception {

    mvc.perform(get("/api/gruppen/{ID}", "-1")).
        andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("Abruf zeigeAusgleich mit gueltiger Id liefert Ausgleiche und Status-Code 200")
  void test05() throws Exception {
    Transaktion transaktion = new Transaktion("Peter", "Ben", Money.of(20, "EUR"));
    when(service.berechneTransaktionen(0L)).thenReturn(List.of(transaktion));

    MvcResult mvcResult = mvc.perform(get("/api/gruppen/{ID}/ausgleich", "0")).
        andExpect(status().isOk()).andReturn();

    assertThat(mvcResult.getResponse().getContentAsString())
        .isEqualTo("[{\"von\":\"Peter\",\"an\":\"Ben\",\"cents\":2000}]");
  }
  @Test
  @DisplayName("Abruf zeigeAusgleich mit ungueltiger Id liefert Status-Code 404")
  void test06() throws Exception {

    mvc.perform(get("/api/gruppen/{ID}/ausgleich", "-1")).
        andExpect(status().isNotFound());

  }

}
