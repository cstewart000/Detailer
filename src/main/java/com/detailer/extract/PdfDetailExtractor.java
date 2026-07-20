package com.detailer.extract;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PdfDetailExtractor {
  private static final Logger log = LoggerFactory.getLogger(PdfDetailExtractor.class);

  public List<ExtractedDetail> extract(Path pdf, String sourceName) throws IOException {
    List<ExtractedDetail> details = new ArrayList<>();
    try (PDDocument doc = Loader.loadPDF(pdf.toFile())) {
      int pages = doc.getNumberOfPages();
      log.info("PDF {} has {} pages", sourceName, pages);
      PDFTextStripper stripper = new PDFTextStripper();
      for (int i = 1; i <= pages; i++) {
        stripper.setStartPage(i);
        stripper.setEndPage(i);
        String raw = stripper.getText(doc);
        String content = filterTitleBlockLines(raw);
        if (content.isBlank()) {
          log.info("Skipping empty/title-only page {}", i);
          continue;
        }
        details.add(pageDetail(content, i, sourceName, pages));
      }
    }
    log.info("Extracted {} PDF details from {}", details.size(), sourceName);
    return details;
  }

  private ExtractedDetail pageDetail(String content, int page, String source, int total) {
    ExtractedDetail d = new ExtractedDetail();
    String firstLine = content.lines().findFirst().orElse("Page " + page).trim();
    d.setTitle(firstLine.length() > 80 ? firstLine.substring(0, 80) : firstLine);
    d.setContentText(content);
    d.setGeometryDxf(textAsPolylineNote(content));
    d.getTags().add("pdf");
    d.getTags().add("page-" + page);
    d.getTags().add(source.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-"));
    for (String token : content.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
      if (token.length() >= 3 && token.length() <= 32) {
        d.getTags().add(token);
      }
      if (d.getTags().size() > 24) {
        break;
      }
    }
    d.setMetadataJson("{\"page\":" + page + ",\"totalPages\":" + total + "}");
    return d;
  }

  private static String filterTitleBlockLines(String raw) {
    StringBuilder sb = new StringBuilder();
    for (String line : raw.split("\\R")) {
      String t = line.trim();
      if (t.isEmpty() || TitleBlockFilter.looksLikeTitleText(t)) {
        continue;
      }
      sb.append(t).append('\n');
    }
    return sb.toString().trim();
  }

  /** Placeholder geometry so PDF details still produce openable DXF. */
  private static String textAsPolylineNote(String content) {
    String note = content.length() > 120 ? content.substring(0, 120) : content;
    note = note.replace('\n', ' ');
    return "0\nTEXT\n8\n0\n10\n0\n20\n0\n30\n0\n40\n2.5\n1\n" + note + "\n";
  }
}
