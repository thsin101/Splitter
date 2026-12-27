package com.jothobe.web.api;

import com.jothobe.appservice.SplitterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;


public class ValidationTest {

  RestController restController;

  @BeforeEach
  void beforeEach() {
    restController = new RestController(mock(SplitterService.class));
  }


  @Test
  @DisplayName("Buchstabe in ID ist ungueltig")
  void test01() {

    boolean validId = restController.isValidId("23A3");

    assertThat(validId).isFalse();

  }

  @Test
  @DisplayName("Zeichen in ID ist ungueltig")
  void test02() {
    boolean validId = restController.isValidId("23$3");

    assertThat(validId).isFalse();

  }

  @Test
  @DisplayName("negative ID ist ungueltig")
  void test03() {
    boolean validId = restController.isValidId("-3");

    assertThat(validId).isFalse();

  }
}
