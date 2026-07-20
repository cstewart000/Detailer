package com.detailer.cli;

import com.detailer.domain.Detail;
import com.detailer.service.SearchService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Component
@Command(name = "download", description = "Copy attributed DXF for a detail id")
public class DownloadCommand implements Callable<Integer> {
  private static final Logger log = LoggerFactory.getLogger(DownloadCommand.class);
  private final SearchService search;

  @Parameters(index = "0", description = "Detail id")
  private String detailId;

  @Option(names = {"-o", "--out"}, description = "Output path", required = true)
  private Path out;

  public DownloadCommand(SearchService search) {
    this.search = search;
  }

  @Override
  public Integer call() throws Exception {
    Detail d = search.get(detailId)
        .orElseThrow(() -> new IllegalArgumentException("Detail not found: " + detailId));
    Path src = Path.of(d.getDxfPath());
    Files.createDirectories(out.toAbsolutePath().getParent() == null
        ? Path.of(".") : out.toAbsolutePath().getParent());
    Files.copy(src, out, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    log.info("CLI downloaded {} -> {}", detailId, out);
    System.out.println("Wrote " + out.toAbsolutePath());
    return 0;
  }
}
