package com.jothobe.web;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public record GruppenName(@NotBlank(message = "Name darf nicht leer sein")
                          @Size(max = 30,message = "Name muss weniger als 30 Zeichen haben") String name) {
}
