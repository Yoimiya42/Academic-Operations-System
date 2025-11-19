package uk.ac.ucl.comp0010.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import uk.ac.ucl.comp0010.model.Grade;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;

/**
 * Customizes Spring Data REST (SDR) configuration by implementing {@link RepositoryRestConfigurer}.
 */
@Configuration
public class RestConfiguration implements RepositoryRestConfigurer {

  /**
   * Overrides the default Spring Data REST configuration.
   * This method forces SDR to expose the primary key (ID) field for the {@code Student}, {@code
   * Module}, and {@code Grade} entities. By default, SDR omits the ID from the JSON payload in
   * favor of HATEOAS self-links, but frontends often require the explicit ID.
   *
   * @param config The main SDR configuration object provided by Spring.
   * @param cors   The CORS registry (unused in this implementation but part of the interface).
   */
  @Override
  public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config,
      CorsRegistry cors) {
    config.exposeIdsFor(Student.class);
    config.exposeIdsFor(Module.class);
    config.exposeIdsFor(Grade.class);
    config.exposeIdsFor(Registration.class);
  }

}
