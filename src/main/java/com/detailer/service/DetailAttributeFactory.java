package com.detailer.service;

import com.detailer.domain.Detail;
import com.detailer.domain.SourceDrawing;
import com.detailer.extract.ExtractedDetail;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class DetailAttributeFactory {
  private DetailAttributeFactory() {}

  static Map<String, String> attrs(SourceDrawing src, Detail d, ExtractedDetail ed) {
    Map<String, String> m = new LinkedHashMap<>();
    m.put("SOURCE_FILE", src.getOriginalName());
    m.put("SOURCE_ID", src.getId());
    m.put("DETAIL_ID", d.getId());
    m.put("TITLE", ed.getTitle());
    m.put("CONTENT", ed.getContentText());
    m.put("TAGS", String.join(",", ed.getTags()));
    m.put("METADATA", ed.getMetadataJson());
    m.put("UPLOADED_AT", String.valueOf(src.getUploadedAt()));
    return m;
  }

  static String detectFormat(String name, String hint) {
    if (hint != null && !hint.isBlank()) {
      return hint.toLowerCase(Locale.ROOT);
    }
    String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
    if (n.endsWith(".pdf")) return "pdf";
    if (n.endsWith(".dxf")) return "dxf";
    if (n.endsWith(".dwg")) return "dwg";
    throw new IllegalArgumentException("Unknown file type: " + name);
  }
}
