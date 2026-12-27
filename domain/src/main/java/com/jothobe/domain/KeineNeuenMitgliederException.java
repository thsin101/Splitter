package com.jothobe.domain;

public class KeineNeuenMitgliederException extends RuntimeException {

  public KeineNeuenMitgliederException() {
    super("Nach Ausgabe keine neuen Mitglieder mehr");
  }
}
