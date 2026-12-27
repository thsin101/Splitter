package com.jothobe.domain;

import org.javamoney.moneta.Money;

public record Transaktion(String zahler, String empfaenger, Money betrag) {
  public boolean contains(String user) {
    return zahler.equals(user) || empfaenger.equals(user);
  }

  public Integer centBetrag() {
    return betrag.multiply(100).getNumber().intValueExact();
  }
}
