package com.jothobe.web.api;

import com.jothobe.appservice.GruppeNichtVorhandenException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;

class APIErrorHandlerAdvice {

  @ExceptionHandler(GruppeNichtVorhandenException.class)
  public HttpStatus handleException() {
    return HttpStatus.NOT_FOUND;
  }
}
