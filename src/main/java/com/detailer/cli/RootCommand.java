package com.detailer.cli;

import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;

@Component
@Command(
    name = "detailer",
    mixinStandardHelpOptions = true,
    description = "Detailer CLI — upload, search, and download drawing details",
    subcommands = {UploadCommand.class, SearchCommand.class, DownloadCommand.class})
public class RootCommand implements Runnable {
  @Override
  public void run() {
    System.out.println("Use subcommands: upload | search | download. Try --help");
  }
}
