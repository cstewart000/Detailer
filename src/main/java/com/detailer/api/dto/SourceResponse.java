package com.detailer.api.dto;

import com.detailer.domain.SourceDrawing;
import java.time.Instant;
import java.util.List;

public record SourceResponse(
    String id,
    String originalName,
    String format,
    String status,
    String message,
    Instant uploadedAt,
    List<DetailResponse> details
) {
  public static SourceResponse from(SourceDrawing s) {
    return new SourceResponse(
        s.getId(),
        s.getOriginalName(),
        s.getFormat(),
        s.getStatus(),
        s.getMessage(),
        s.getUploadedAt(),
        s.getDetails().stream().map(DetailResponse::from).toList());
  }
}
