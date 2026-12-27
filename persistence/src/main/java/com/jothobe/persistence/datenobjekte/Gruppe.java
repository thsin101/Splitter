package com.jothobe.persistence.datenobjekte;

import org.springframework.data.annotation.Id;

import java.util.List;

public record Gruppe(@Id Long id, String name, List<Person> mitglieder, boolean geschlossen, List<Ausgabe> Ausgaben) {

}
