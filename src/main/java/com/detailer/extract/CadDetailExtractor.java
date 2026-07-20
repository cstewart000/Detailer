package com.detailer.extract;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class CadDetailExtractor {
  private static final Logger log = LoggerFactory.getLogger(CadDetailExtractor.class);
  private final DxfReader reader = new DxfReader();

  public List<ExtractedDetail> extractFromDxf(Path dxf, String sourceName) throws IOException {
    List<DxfEntity> all = reader.readEntities(dxf);
    List<DxfEntity> kept = all.stream()
        .filter(e -> TitleBlockFilter.keepEntity(e.getLayer(), e.getText()))
        .filter(e -> e.getType() != null && !"SEQEND".equalsIgnoreCase(e.getType()))
        .toList();
    log.info("CAD filter kept {}/{} entities from {}", kept.size(), all.size(), sourceName);

    Map<String, List<DxfEntity>> byLayer = new LinkedHashMap<>();
    for (DxfEntity e : kept) {
      byLayer.computeIfAbsent(e.getLayer(), k -> new ArrayList<>()).add(e);
    }
    if (byLayer.isEmpty()) {
      byLayer.put("MODEL", kept);
    }

    List<ExtractedDetail> details = new ArrayList<>();
    for (Map.Entry<String, List<DxfEntity>> entry : byLayer.entrySet()) {
      details.add(toDetail(entry.getKey(), entry.getValue(), sourceName));
    }
    return details;
  }

  private ExtractedDetail toDetail(String layer, List<DxfEntity> entities, String sourceName) {
    ExtractedDetail d = new ExtractedDetail();
    String title = "Detail-" + layer;
    String text = entities.stream()
        .map(DxfEntity::getText)
        .filter(t -> t != null && !t.isBlank())
        .collect(Collectors.joining(" | "));
    if (!text.isBlank()) {
      String first = text.split("\\|")[0].trim();
      if (!first.isBlank() && first.length() < 80) {
        title = first;
      }
    }
    d.setTitle(title);
    d.setContentText(text.isBlank() ? "Geometry from layer " + layer : text.trim());
    d.setGeometryDxf(entities.stream().map(DxfEntity::getRawChunk).collect(Collectors.joining()));
    d.getTags().add(layer.toLowerCase(Locale.ROOT));
    d.getTags().add("cad");
    d.getTags().add(sourceName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-"));
    for (String token : d.getContentText().toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
      if (token.length() >= 3 && token.length() <= 32) {
        d.getTags().add(token);
      }
      if (d.getTags().size() > 24) {
        break;
      }
    }
    d.setMetadataJson("{\"layer\":\"" + layer + "\",\"entityCount\":" + entities.size() + "}");
    return d;
  }
}
