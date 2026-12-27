package com.jothobe.web.api.datenobjekte;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

public record APIAuslage(@NotNull(message = "Darf nicht null sein") String grund,
                         @Pattern(regexp = "([a-zA-Z0-9](?:-(?=[a-zA-Z0-9])|[a-zA-Z0-9])*(?<=[a-zA-Z0-9]))",
                             message = "Entspricht nicht den GitHub Richtlinien")
                         @Size(max = 39, message = "GitHub Name darf nicht laenger als 39 sein")
                         @NotNull(message = "Darf nicht null sein") String glaeubiger,
                         @Min(value = 0, message = "Betrag soll größer 0 sein") @NotNull(message = "Darf nicht null sein") Double cent,
                         @NotNull(message = "Darf nicht null sein") @NotEmpty List<@Pattern(regexp = "([a-zA-Z0-9](?:-(?=[a-zA-Z0-9])|[a-zA-Z0-9])*(?<=[a-zA-Z0-9]))",
                             message = "Entspricht nicht den GitHub Richtlinien")
                         @Size(max = 39, message = "GitHub Name darf nicht laenger als 39 sein")
                         @NotNull(message = "Darf nicht null sein") String> schuldner) {
}
