package zoo.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main server application class for the Zoo project.
 * <p>
 * Entry point for the Zoo server Spring Boot application.
 * This class bootstraps and launches the Spring application context.
 * Annotated with {@code @SpringBootApplication} to enable component scanning,
 * auto-configuration, and property support. Running this class will start
 * the embedded web server and initialize all configured Spring components.
 */
@SpringBootApplication
public final class ServerApplication {

  /**
   * Private constructor to prevent instantiation of utility class.
   */
  private ServerApplication() {
    throw new UnsupportedOperationException("Utility class");
  }

  /**
   * Main method used to launch the Spring Boot application.
   *
   * @param args command-line arguments passed to the application
   */
  public static void main(final String[] args) {
    SpringApplication.run(ServerApplication.class, args);
  }
}
