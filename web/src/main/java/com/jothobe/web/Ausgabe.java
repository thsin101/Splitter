package com.jothobe.web;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;


public record Ausgabe(@NotNull(message = "Darf nicht null sein") List<@NotBlank @NotNull(message = "Darf nicht null sein") String> empfaenger,
                      @Min(value =0, message = "Betrag soll groesser 0 sein") @NotNull(message = "Darf nicht null sein") Double betrag,
                      @Size(max = 60, message = "Beschreibung der Aktivitaet darf nicht laenger als 60 sein")
                      @NotNull(message = "Darf nicht null sein") String aktivitaet) {
}
