package com.detailer.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "details")
public class Detail {
  @Id
  private String id = UUID.randomUUID().toString();

  @ManyToOne(optional = false, fetch = FetchType.EAGER)
  private SourceDrawing source;

  @Column(nullable = false)
  private String title;

  @Column(length = 8000)
  private String contentText;

  @Column(nullable = false)
  private String dxfPath;

  private String metadataJson;
  private Instant createdAt = Instant.now();

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "detail_tags", joinColumns = @JoinColumn(name = "detail_id"))
  @Column(name = "tag")
  private Set<String> tags = new HashSet<>();

  public String getId() { return id; }
  public SourceDrawing getSource() { return source; }
  public void setSource(SourceDrawing source) { this.source = source; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getContentText() { return contentText; }
  public void setContentText(String contentText) { this.contentText = contentText; }
  public String getDxfPath() { return dxfPath; }
  public void setDxfPath(String dxfPath) { this.dxfPath = dxfPath; }
  public String getMetadataJson() { return metadataJson; }
  public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
  public Instant getCreatedAt() { return createdAt; }
  public Set<String> getTags() { return tags; }
  public void setTags(Set<String> tags) { this.tags = tags; }
}
