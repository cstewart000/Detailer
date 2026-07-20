package com.detailer.api.dto;

import com.detailer.domain.Detail;
import java.time.Instant;
import java.util.Set;

public record DetailResponse(
    String id,
    String sourceId,
    String sourceName,
    String title,
    String contentText,
    Set<String> tags,
    String metadataJson,
    Instant createdAt,
    String downloadPath
) {
  public static DetailResponse from(Detail d) {
    return new DetailResponse(
        d.getId(),
        d.getSource().getId(),
        d.getSource().getOriginalName(),
        d.getTitle(),
        d.getContentText(),
        d.getTags(),
        d.getMetadataJson(),
        d.getCreatedAt(),
        "/api/v1/details/" + d.getId() + "/download");
  }
}
