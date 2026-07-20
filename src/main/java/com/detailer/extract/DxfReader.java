package com.detailer.extract;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Lightweight ASCII DXF entity scanner (ENTITIES section). */
public class DxfReader {
  private static final Logger log = LoggerFactory.getLogger(DxfReader.class);

  public List<DxfEntity> readEntities(Path dxf) throws IOException {
    List<String> lines = Files.readAllLines(dxf, StandardCharsets.ISO_8859_1);
    log.info("DXF read {} lines from {}", lines.size(), dxf.getFileName());
    List<DxfEntity> entities = new ArrayList<>();
    boolean inEntities = false;
    StringBuilder chunk = new StringBuilder();
    DxfEntity current = null;

    for (int i = 0; i + 1 < lines.size(); i += 2) {
      String code = lines.get(i).trim();
      String value = lines.get(i + 1);
      if ("2".equals(code) && "ENTITIES".equalsIgnoreCase(value.trim())) {
        inEntities = true;
        continue;
      }
      if (inEntities && "0".equals(code) && "ENDSEC".equalsIgnoreCase(value.trim())) {
        if (current != null) {
          current.setRawChunk(chunk.toString());
          entities.add(current);
        }
        break;
      }
      if (!inEntities) {
        continue;
      }
      if ("0".equals(code)) {
        if (current != null) {
          current.setRawChunk(chunk.toString());
          entities.add(current);
        }
        current = new DxfEntity();
        current.setType(value.trim());
        chunk.setLength(0);
        chunk.append("0\n").append(value).append('\n');
      } else if (current != null) {
        chunk.append(code).append('\n').append(value).append('\n');
        if ("8".equals(code)) {
          current.setLayer(value.trim());
        }
        if ("1".equals(code) || "3".equals(code)) {
          current.setText(current.getText() + " " + value.trim());
        }
      }
    }
    log.info("Parsed {} DXF entities", entities.size());
    return entities;
  }
}
