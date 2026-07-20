package com.detailer.service;

import com.detailer.config.StorageProperties;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StorageService {
  private static final Logger log = LoggerFactory.getLogger(StorageService.class);
  private final Path storageDir;
  private final Path extractDir;

  public StorageService(StorageProperties props) throws IOException {
    this.storageDir = Path.of(props.getStorageDir()).toAbsolutePath().normalize();
    this.extractDir = Path.of(props.getExtractDir()).toAbsolutePath().normalize();
    Files.createDirectories(storageDir);
    Files.createDirectories(extractDir);
    log.info("Storage dirs ready: uploads={}, extract={}", storageDir, extractDir);
  }

  public Path storeUpload(MultipartFile file) throws IOException {
    String safe = sanitize(file.getOriginalFilename());
    Path dest = storageDir.resolve(UUID.randomUUID() + "_" + safe);
    try (InputStream in = file.getInputStream()) {
      Files.copy(in, dest);
    }
    log.info("Stored upload {} -> {}", safe, dest);
    return dest;
  }

  public Path storeUpload(Path localFile, String originalName) throws IOException {
    Path dest = storageDir.resolve(UUID.randomUUID() + "_" + sanitize(originalName));
    Files.copy(localFile, dest);
    log.info("Stored local file {} -> {}", originalName, dest);
    return dest;
  }

  public Path detailDxfPath(String detailId) {
    return extractDir.resolve(detailId + ".dxf");
  }

  public Path workDir(String sourceId) throws IOException {
    Path dir = extractDir.resolve("work_" + sourceId);
    Files.createDirectories(dir);
    return dir;
  }

  private static String sanitize(String name) {
    if (name == null || name.isBlank()) {
      return "upload.bin";
    }
    return name.replaceAll("[^a-zA-Z0-9._-]", "_");
  }
}
