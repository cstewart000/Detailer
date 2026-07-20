package com.detailer.api;

import com.detailer.api.dto.DetailResponse;
import com.detailer.domain.Detail;
import com.detailer.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/details")
@Tag(name = "Details", description = "Search and download attributed detail DXF files")
public class DetailController {
  private static final Logger log = LoggerFactory.getLogger(DetailController.class);
  private final SearchService search;

  public DetailController(SearchService search) {
    this.search = search;
  }

  @GetMapping
  @Operation(summary = "Search details by tag, title, or content")
  public List<DetailResponse> search(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String tag) {
    List<Detail> hits = tag != null && !tag.isBlank() ? search.searchByTag(tag) : search.search(q);
    return hits.stream().map(DetailResponse::from).toList();
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get detail metadata")
  public DetailResponse get(@PathVariable String id) {
    Detail d = search.get(id).orElseThrow(() -> new IllegalArgumentException("Not found: " + id));
    return DetailResponse.from(d);
  }

  @GetMapping("/{id}/download")
  @Operation(summary = "Download attributed DXF for a detail")
  public ResponseEntity<Resource> download(@PathVariable String id) throws Exception {
    Detail d = search.get(id).orElseThrow(() -> new IllegalArgumentException("Not found: " + id));
    Path path = Path.of(d.getDxfPath());
    if (!Files.exists(path)) {
      throw new IllegalStateException("DXF missing on disk: " + path);
    }
    log.info("Download detail {} file={}", id, path.getFileName());
    Resource body = new FileSystemResource(path);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"" + id + ".dxf\"")
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(body);
  }
}
