package com.detailer.extract;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Writes R12-ish DXF with DETAIL_META block attributes. */
public class DxfWriter {
  private static final Logger log = LoggerFactory.getLogger(DxfWriter.class);

  public void writeAttributed(Path out, String geometryBody, Map<String, String> attrs)
      throws IOException {
    StringBuilder sb = new StringBuilder();
    sb.append("0\nSECTION\n2\nHEADER\n9\n$ACADVER\n1\nAC1009\n0\nENDSEC\n");
    sb.append("0\nSECTION\n2\nTABLES\n0\nTABLE\n2\nLAYER\n70\n1\n");
    sb.append("0\nLAYER\n2\n0\n70\n0\n62\n7\n6\nCONTINUOUS\n0\nENDTAB\n0\nENDSEC\n");
    sb.append("0\nSECTION\n2\nBLOCKS\n");
    sb.append("0\nBLOCK\n8\n0\n2\nDETAIL_META\n70\n2\n10\n0\n20\n0\n30\n0\n3\nDETAIL_META\n");
    sb.append("0\nENDBLK\n0\nENDSEC\n");
    sb.append("0\nSECTION\n2\nENTITIES\n");
    if (geometryBody != null && !geometryBody.isBlank()) {
      sb.append(geometryBody);
      if (!geometryBody.endsWith("\n")) {
        sb.append('\n');
      }
    }
    sb.append("0\nINSERT\n8\n0\n2\nDETAIL_META\n10\n0\n20\n0\n30\n0\n");
    int y = 0;
    for (Map.Entry<String, String> e : attrs.entrySet()) {
      String tag = sanitize(e.getKey());
      String val = sanitize(e.getValue() == null ? "" : e.getValue());
      if (val.length() > 250) {
        val = val.substring(0, 250);
      }
      sb.append("0\nATTRIB\n8\n0\n10\n0\n20\n").append(y).append("\n30\n0\n");
      sb.append("1\n").append(val).append("\n2\n").append(tag).append("\n70\n0\n");
      y -= 5;
    }
    sb.append("0\nSEQEND\n8\n0\n");
    sb.append("0\nENDSEC\n0\nEOF\n");
    Files.createDirectories(out.getParent());
    Files.writeString(out, sb.toString(), StandardCharsets.UTF_8);
    log.info("Wrote attributed DXF {} ({} attrs)", out, attrs.size());
  }

  private static String sanitize(String s) {
    return s.replace('\n', ' ').replace('\r', ' ');
  }
}
