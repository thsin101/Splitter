package com.jothobe.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ValidationTest {
  @Test
  @DisplayName("Gruppennamen duerfen nicht laenger als 30 sein")
  void test01() {
    GruppenName name = new GruppenName("1234567890123456789012345678901");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GruppenName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }

  @Test
  @DisplayName("Gruppennamen duerfen nicht leer sein")
  void test02() {
    GruppenName name = new GruppenName("");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GruppenName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }

  @Test
  @DisplayName("Gruppennamen duerfen nicht aus Leerzeichen bestehen")
  void test03() {
    GruppenName name = new GruppenName("     ");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GruppenName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen nicht mit Bindestrich beginnen")
  void test04() {
    GitHubName name = new GitHubName ("-Peter");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen nicht aufeinanderfolgende Bindestriche enthalten")
  void test05() {
    GitHubName name = new GitHubName ("Peter--Peter");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen nicht mit Bindestrich enden")
  void test06() {
    GitHubName name = new GitHubName ("Peter-");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen nicht laenger als 39 sein")
  void test07() {
    GitHubName name = new GitHubName ("qwertzuiopqwertzuiopqwertzuiopqwertzuiop");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    System.out.println(violations);
    assertThat(violations.size()).isEqualTo(1);
  }

  @Test
  @DisplayName("GitHubnamen duerfen keine Zeichen bis auf Bindestrich enthalten")
  void test08() {
    GitHubName name = new GitHubName ("Peter$Peter");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen nicht leer sein")
  void test09() {
    GitHubName name = new GitHubName (" ");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("GitHubnamen duerfen keine Leerzeichen beinhaltet")
  void test10() {
    GitHubName name = new GitHubName ("Peter Peter");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(name);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Eine Ausgabe darf keinen negativen Betrag haben")
  void test11() {
    Ausgabe ausgabe= new Ausgabe(List.of("Peter"),-22.0,"Essen");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Eine Ausgabe darf keine leere Empfaengerliste haben")
  void test12() {
    Ausgabe ausgabe= new Ausgabe(List.of(""),22.0,"Essen");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Eine Ausgabe darf keine Empfaengerliste aus leerzeichen haben")
  void test13() {
    Ausgabe ausgabe= new Ausgabe(List.of("  "),22.0,"Essen");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Die Aktivitaet einer Ausgabe darf nicht laenger als 60 zeichen sein")
  void test14() {
    String langeAktivitaet= Stream.generate(() -> "s").limit(61).collect(Collectors.joining());
    Ausgabe ausgabe= new Ausgabe(List.of("Peter"),22.0,langeAktivitaet);
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Die Aktivitaet einer Ausgabe darf leer sein")
  void test15() {
    Ausgabe ausgabe= new Ausgabe(List.of("Peter"),22.0,"");
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(0);
  }
  @Test
  @DisplayName("Die Ausgabe darf keine Nullfelder haben")
  void test16() {
    Ausgabe ausgabe = new Ausgabe(null, null, null);
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<Ausgabe>> violations = validator.validate(ausgabe);
    assertThat(violations.size()).isEqualTo(3);
  }
  @Test
  @DisplayName("Githubname darf keine Nullfelder haben")
  void test17() {
    GitHubName gitHubName = new GitHubName(null);
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GitHubName>> violations = validator.validate(gitHubName);
    assertThat(violations.size()).isEqualTo(1);
  }
  @Test
  @DisplayName("Gruppenname darf keine Nullfelder haben")
  void test18() {
    GruppenName gruppenName = new GruppenName(null);
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    Set<ConstraintViolation<GruppenName>> violations = validator.validate(gruppenName);
    assertThat(violations.size()).isEqualTo(1);
  }

}
