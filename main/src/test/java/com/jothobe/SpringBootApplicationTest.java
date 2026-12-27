package com.jothobe;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class SpringBootApplicationTest {
  @Test
  @DisplayName("Spring Boot context laed")
  void contextLoad(){

  }

}
