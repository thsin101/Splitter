package com.jothobe.web;

import com.jothobe.appservice.GruppeNichtVorhandenException;
import com.jothobe.domain.KeineNeuenMitgliederException;
import com.jothobe.domain.PersonNichtInGruppeException;
import org.springframework.data.relational.core.conversion.DbActionExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ErrorHandlerAdvice {

  @ExceptionHandler(GruppeNichtVorhandenException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String handleException(GruppeNichtVorhandenException gruppeNichtVorhandenException, Model model) {
    model.addAttribute("error", gruppeNichtVorhandenException.getMessage());
    return "error";
  }
  @ExceptionHandler({PersonNichtInGruppeException.class, KeineNeuenMitgliederException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String handleException2(RuntimeException exception, Model model) {
    model.addAttribute("error", exception.getMessage());
    return "error";
  }
  @ExceptionHandler({DbActionExecutionException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public String handleException3(DbActionExecutionException exception, Model model) {
    model.addAttribute("error", "Leider wurde gleichzeitig noch eine weiter Aenderung vorgenommen ");
    return "error";
  }


}
