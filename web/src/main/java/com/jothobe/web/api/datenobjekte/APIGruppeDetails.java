package com.jothobe.web.api.datenobjekte;

import com.jothobe.web.api.datenobjekte.APIAuslage;

import java.util.List;

public record APIGruppeDetails(String gruppe, String name, List<String> personen, boolean geschlossen,
                               List<APIAuslage> ausgaben) {
}
