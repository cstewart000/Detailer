package com.detailer.cli;

import com.detailer.domain.SourceDrawing;
import com.detailer.service.UploadService;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Component
@Command(name = "upload", description = "Upload a DWG/DXF/PDF and extract details")
public class UploadCommand implements Callable<Integer> {
  private static final Logger log = LoggerFactory.getLogger(UploadCommand.class);
  private final UploadService uploads;

  @Parameters(index = "0", description = "Path to drawing file")
  private Path file;

  public UploadCommand(UploadService uploads) {
    this.uploads = uploads;
  }

  @Override
  public Integer call() throws Exception {
    log.info("CLI upload {}", file);
    SourceDrawing s = uploads.uploadPath(file, file.getFileName().toString());
    System.out.printf("Source %s status=%s details=%d%n",
        s.getId(), s.getStatus(), s.getDetails().size());
    s.getDetails().forEach(d ->
        System.out.printf("  detail %s title=%s tags=%s%n", d.getId(), d.getTitle(), d.getTags()));
    return "DONE".equals(s.getStatus()) ? 0 : 1;
  }
}
