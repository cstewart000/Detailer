package com.detailer.service;

import com.detailer.domain.SourceDrawing;
import com.detailer.repo.SourceDrawingRepo;
import java.nio.file.Path;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadService {
  private static final Logger log = LoggerFactory.getLogger(UploadService.class);
  private final StorageService storage;
  private final SourceDrawingRepo sources;
  private final ExtractionPipeline pipeline;

  public UploadService(StorageService storage, SourceDrawingRepo sources,
      ExtractionPipeline pipeline) {
    this.storage = storage;
    this.sources = sources;
    this.pipeline = pipeline;
  }

  public SourceDrawing upload(MultipartFile file) throws Exception {
    Path stored = storage.storeUpload(file);
    return ingest(file.getOriginalFilename(), file.getContentType(), stored);
  }

  public SourceDrawing uploadPath(Path local, String originalName) throws Exception {
    Path stored = storage.storeUpload(local, originalName);
    return ingest(originalName, guessType(originalName), stored);
  }

  private SourceDrawing ingest(String name, String contentType, Path stored) {
    SourceDrawing s = new SourceDrawing();
    s.setOriginalName(name);
    s.setContentType(contentType == null ? "application/octet-stream" : contentType);
    s.setStoredPath(stored.toString());
    s.setFormat(formatOf(name));
    s.setStatus("PENDING");
    sources.save(s);
    log.info("Queued source {} format={}", s.getId(), s.getFormat());
    return pipeline.process(s);
  }

  private static String formatOf(String name) {
    String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
    if (n.endsWith(".pdf")) return "pdf";
    if (n.endsWith(".dxf")) return "dxf";
    if (n.endsWith(".dwg")) return "dwg";
    throw new IllegalArgumentException("Only .pdf, .dxf, .dwg supported");
  }

  private static String guessType(String name) {
    String f = formatOf(name);
    return switch (f) {
      case "pdf" -> "application/pdf";
      case "dxf", "dwg" -> "application/acad";
      default -> "application/octet-stream";
    };
  }
}
