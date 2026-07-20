package com.detailer.extract;

/** Minimal DXF entity used during parse/write. */
public class DxfEntity {
  private String type;
  private String layer = "0";
  private String text = "";
  private String rawChunk = "";

  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
  public String getLayer() { return layer; }
  public void setLayer(String layer) { this.layer = layer; }
  public String getText() { return text; }
  public void setText(String text) { this.text = text; }
  public String getRawChunk() { return rawChunk; }
  public void setRawChunk(String rawChunk) { this.rawChunk = rawChunk; }
}
