package com.detailer.api;

import com.detailer.api.dto.SourceResponse;
import com.detailer.domain.SourceDrawing;
import com.detailer.repo.SourceDrawingRepo;
import com.detailer.service.UploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/sources")
@Tag(name = "Sources", description = "Upload and inspect source drawings")
public class UploadController {
  private static final Logger log = LoggerFactory.getLogger(UploadController.class);
  private final UploadService uploads;
  private final SourceDrawingRepo sources;

  public UploadController(UploadService uploads, SourceDrawingRepo sources) {
    this.uploads = uploads;
    this.sources = sources;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(summary = "Upload a DWG, DXF, or PDF drawing for detail extraction")
  public SourceResponse upload(@RequestPart("file") MultipartFile file) throws Exception {
    log.info("API upload: {}", file.getOriginalFilename());
    return SourceResponse.from(uploads.upload(file));
  }

  @GetMapping
  @Operation(summary = "List uploaded source drawings")
  public List<SourceResponse> list() {
    return sources.findAll().stream().map(SourceResponse::from).toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a source drawing and its extracted details")
  public SourceResponse get(@PathVariable String id) {
    SourceDrawing s = sources.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Source not found: " + id));
    return SourceResponse.from(s);
  }
}
