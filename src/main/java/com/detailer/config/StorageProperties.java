package com.detailer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "detailer")
public class StorageProperties {
  private String storageDir = "./uploads";
  private String extractDir = "./extracted";
  private String dwgConverter = "dwg2dxf";

  public String getStorageDir() {
    return storageDir;
  }

  public void setStorageDir(String storageDir) {
    this.storageDir = storageDir;
  }

  public String getExtractDir() {
    return extractDir;
  }

  public void setExtractDir(String extractDir) {
    this.extractDir = extractDir;
  }

  public String getDwgConverter() {
    return dwgConverter;
  }

  public void setDwgConverter(String dwgConverter) {
    this.dwgConverter = dwgConverter;
  }
}
