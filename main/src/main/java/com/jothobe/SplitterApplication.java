package com.jothobe;

import com.jothobe.appservice.SplitterRepository;
import com.jothobe.appservice.SplitterService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;


@SpringBootApplication
public class SplitterApplication {

  public static void main(String[] args) {
    SpringApplication.run(SplitterApplication.class, args);
  }

  @Bean
  SplitterService service(SplitterRepository repo) {
    return new SplitterService(repo);
  }

}
