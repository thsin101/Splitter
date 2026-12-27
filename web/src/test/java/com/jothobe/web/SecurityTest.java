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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WebController.class)
@ContextConfiguration(classes = TestApp.class)
public class SecurityTest {
  @Autowired
  MockMvc mvc;

  @MockBean
  SplitterService service;

  @Test
  @DisplayName("Wenn nicht authentifiziert, wird bei Aufruf von /splitter 401 zurueckgegeben")
  void test01() throws Exception {
    mvc.perform(get("/splitter")).andExpect(status().isUnauthorized());
  }
  @Test
  @DisplayName("Wenn nicht authentifiziert, wird bei Aufruf von / 401 zurueckgegeben")
  void test02() throws Exception {
    mvc.perform(get("/")).andExpect(status().isUnauthorized());
  }
  @Test
  @DisplayName("Wenn nicht authentifiziert, wird bei Aufruf von /splitter/gruppe 401 zurueckgegeben")
  void test03() throws Exception {
    mvc.perform(get("/splitter/gruppe")).andExpect(status().isUnauthorized());
  }
  @Test
  @DisplayName("Wenn kein csrf-Token vorliegt, wird bei Aufruf von /splitter/gruppe/addMitglied 403 zurueckgegeben")
  void test04() throws Exception {
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gruppenId","0").param("gitHubName","Peter")).andExpect(status().isForbidden());
  }
  @Test
  @DisplayName("Wenn ein csrf-Token vorliegt aber Person nicht authentifiziert ist, wird bei Aufruf von /splitter/gruppe/addMitglied 401 zurueckgegeben")
  void test05() throws Exception {
    mvc.perform(post("/splitter/gruppe/addMitglied").param("gruppenId","0").param("gitHubName","Peter").with(csrf())).andExpect(status().isUnauthorized());
  }
  @Test
  @DisplayName("Wenn Person authentifiziert ist, wird bei Aufruf von /splitter 200 zurueckgegeben")
  @WithMockOAuth2User
  void test06() throws Exception {
    mvc.perform(get("/splitter")).andExpect(status().isOk());
  }

}
