package uk.ac.ucl.comp0010;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * The class contains the main function that runs the application by springboot.
 */

@SpringBootApplication
public class Comp0010CourseworkGroup12Application {

  private static final Logger log = LoggerFactory
          .getLogger(Comp0010CourseworkGroup12Application.class);

  public static void main(String[] args) {
    SpringApplication.run(Comp0010CourseworkGroup12Application.class, args);
  }
}
