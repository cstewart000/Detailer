package com.detailer.service;

import com.detailer.domain.Detail;
import com.detailer.domain.SourceDrawing;
import com.detailer.extract.CadDetailExtractor;
import com.detailer.extract.DwgConverter;
import com.detailer.extract.DxfWriter;
import com.detailer.extract.ExtractedDetail;
import com.detailer.extract.PdfDetailExtractor;
import com.detailer.repo.DetailRepo;
import com.detailer.repo.SourceDrawingRepo;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExtractionPipeline {
  private static final Logger log = LoggerFactory.getLogger(ExtractionPipeline.class);
  private final SourceDrawingRepo sources;
  private final DetailRepo details;
  private final StorageService storage;
  private final CadDetailExtractor cad;
  private final PdfDetailExtractor pdf;
  private final DwgConverter dwg;
  private final DxfWriter writer = new DxfWriter();

  public ExtractionPipeline(SourceDrawingRepo sources, DetailRepo details, StorageService storage,
      CadDetailExtractor cad, PdfDetailExtractor pdf, DwgConverter dwg) {
    this.sources = sources;
    this.details = details;
    this.storage = storage;
    this.cad = cad;
    this.pdf = pdf;
    this.dwg = dwg;
  }

  @Transactional
  public SourceDrawing process(SourceDrawing source) {
    try {
      source.setStatus("PROCESSING");
      sources.save(source);
      Path path = Path.of(source.getStoredPath());
      String fmt = DetailAttributeFactory.detectFormat(source.getOriginalName(), source.getFormat());
      List<ExtractedDetail> extracted = switch (fmt) {
        case "pdf" -> pdf.extract(path, source.getOriginalName());
        case "dxf" -> cad.extractFromDxf(path, source.getOriginalName());
        case "dwg" -> cad.extractFromDxf(
            dwg.toDxf(path, storage.workDir(source.getId())), source.getOriginalName());
        default -> throw new IllegalArgumentException("Unsupported format: " + fmt);
      };
      persistDetails(source, extracted);
      source.setStatus("DONE");
      source.setMessage("Extracted " + extracted.size() + " detail(s)");
      log.info("Source {} done: {} details", source.getId(), extracted.size());
    } catch (Exception e) {
      log.error("Extraction failed for {}: {}", source.getId(), e.getMessage(), e);
      source.setStatus("FAILED");
      source.setMessage(e.getMessage());
    }
    return sources.save(source);
  }

  private void persistDetails(SourceDrawing source, List<ExtractedDetail> extracted)
      throws Exception {
    for (ExtractedDetail ed : extracted) {
      Detail d = new Detail();
      d.setSource(source);
      d.setTitle(ed.getTitle());
      d.setContentText(ed.getContentText());
      d.setTags(ed.getTags());
      d.setMetadataJson(ed.getMetadataJson());
      Path dxf = storage.detailDxfPath(d.getId());
      writer.writeAttributed(dxf, ed.getGeometryDxf(), DetailAttributeFactory.attrs(source, d, ed));
      d.setDxfPath(dxf.toString());
      source.getDetails().add(d);
      details.save(d);
      log.info("Persisted detail {} tags={}", d.getId(), d.getTags());
    }
  }
}
