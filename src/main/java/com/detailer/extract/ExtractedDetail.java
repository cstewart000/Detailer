package com.detailer.extract;

import java.util.LinkedHashSet;
import java.util.Set;

/** Intermediate detail payload before persistence / DXF write. */
public class ExtractedDetail {
  private String title;
  private String contentText;
  private String geometryDxf;
  private final Set<String> tags = new LinkedHashSet<>();
  private String metadataJson = "{}";

  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getContentText() { return contentText; }
  public void setContentText(String contentText) { this.contentText = contentText; }
  public String getGeometryDxf() { return geometryDxf; }
  public void setGeometryDxf(String geometryDxf) { this.geometryDxf = geometryDxf; }
  public Set<String> getTags() { return tags; }
  public String getMetadataJson() { return metadataJson; }
  public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
}
