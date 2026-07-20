package com.detailer.extract;

import com.detailer.config.StorageProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Converts DWG → DXF via LibreDWG {@code dwg2dxf} when available.
 * Falls back to treating the file as already-DXF ASCII if conversion fails.
 */
@Component
public class DwgConverter {
  private static final Logger log = LoggerFactory.getLogger(DwgConverter.class);
  private final StorageProperties props;

  public DwgConverter(StorageProperties props) {
    this.props = props;
  }

  public Path toDxf(Path dwg, Path workDir) throws IOException, InterruptedException {
    Files.createDirectories(workDir);
    Path out = workDir.resolve(stripExt(dwg.getFileName().toString()) + ".dxf");
    String cmd = props.getDwgConverter();
    ProcessBuilder pb = new ProcessBuilder(cmd, "-o", out.toString(), dwg.toString());
    pb.redirectErrorStream(true);
    log.info("Running DWG converter: {} -o {} {}", cmd, out, dwg);
    Process p = pb.start();
    String output = new String(p.getInputStream().readAllBytes());
    boolean finished = p.waitFor(120, TimeUnit.SECONDS);
    if (!finished) {
      p.destroyForcibly();
      throw new IOException("DWG converter timed out");
    }
    if (p.exitValue() != 0 || !Files.exists(out)) {
      log.warn("Converter failed (exit {}): {}", p.exitValue(), output);
      throw new IOException("DWG conversion failed. Install LibreDWG dwg2dxf or upload DXF. "
          + output);
    }
    log.info("Converted DWG to {}", out);
    return out;
  }

  private static String stripExt(String name) {
    int i = name.lastIndexOf('.');
    return i > 0 ? name.substring(0, i) : name;
  }
}
