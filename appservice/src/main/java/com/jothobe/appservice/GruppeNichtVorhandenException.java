package com.jothobe.appservice;

public class GruppeNichtVorhandenException extends RuntimeException {
  public GruppeNichtVorhandenException() {
    super("Gruppe ist nicht vorhanden");
  }
}
