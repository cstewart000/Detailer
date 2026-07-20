package com.detailer.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "source_drawings")
public class SourceDrawing {
  @Id
  private String id = UUID.randomUUID().toString();

  @Column(nullable = false)
  private String originalName;

  @Column(nullable = false)
  private String contentType;

  @Column(nullable = false)
  private String storedPath;

  private String format;
  private Instant uploadedAt = Instant.now();
  private String status = "PENDING";
  private String message;

  @OneToMany(mappedBy = "source", cascade = CascadeType.ALL, orphanRemoval = true,
      fetch = FetchType.EAGER)
  private List<Detail> details = new ArrayList<>();

  public String getId() { return id; }
  public String getOriginalName() { return originalName; }
  public void setOriginalName(String originalName) { this.originalName = originalName; }
  public String getContentType() { return contentType; }
  public void setContentType(String contentType) { this.contentType = contentType; }
  public String getStoredPath() { return storedPath; }
  public void setStoredPath(String storedPath) { this.storedPath = storedPath; }
  public String getFormat() { return format; }
  public void setFormat(String format) { this.format = format; }
  public Instant getUploadedAt() { return uploadedAt; }
  public String getStatus() { return status; }
  public void setStatus(String status) { this.status = status; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public List<Detail> getDetails() { return details; }
}
