package com.jothobe.domain;

public class PersonNichtInGruppeException extends RuntimeException {

  public PersonNichtInGruppeException() {
    super("Person ist nicht in der Gruppe");
  }
}
