package com.detailer;

import com.detailer.cli.RootCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import picocli.CommandLine;

@SpringBootApplication
public class DetailerApp {
  private static final Logger log = LoggerFactory.getLogger(DetailerApp.class);

  public static void main(String[] args) {
    SpringApplication app = new SpringApplication(DetailerApp.class);
    if (isCli(args)) {
      log.info("Starting Detailer in CLI mode");
      app.setWebApplicationType(org.springframework.boot.WebApplicationType.NONE);
    } else {
      log.info("Starting Detailer web application");
    }
    app.run(args);
  }

  private static boolean isCli(String[] args) {
    return args.length > 0 && "cli".equalsIgnoreCase(args[0]);
  }

  @Bean
  CommandLineRunner cliRunner(RootCommand root, CommandLine.IFactory factory) {
    return args -> {
      if (!isCli(args)) {
        return;
      }
      String[] cliArgs = java.util.Arrays.copyOfRange(args, 1, args.length);
      int code = new CommandLine(root, factory).execute(cliArgs);
      log.info("CLI finished with exit code {}", code);
      System.exit(code);
    };
  }
}
