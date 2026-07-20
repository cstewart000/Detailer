package com.detailer.service;

import com.detailer.domain.Detail;
import com.detailer.repo.DetailRepo;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SearchService {
  private static final Logger log = LoggerFactory.getLogger(SearchService.class);
  private final DetailRepo details;

  public SearchService(DetailRepo details) {
    this.details = details;
  }

  public List<Detail> search(String query) {
    String q = query == null ? "" : query.trim();
    if (q.isEmpty()) {
      List<Detail> all = details.findAll();
      log.info("Search empty query -> {} details", all.size());
      return all;
    }
    List<Detail> hits = details.search(q);
    log.info("Search '{}' -> {} hits", q, hits.size());
    return hits;
  }

  public List<Detail> searchByTag(String tag) {
    List<Detail> hits = details.searchByTag(tag == null ? "" : tag.trim());
    log.info("Tag search '{}' -> {} hits", tag, hits.size());
    return hits;
  }

  public Optional<Detail> get(String id) {
    return details.findById(id);
  }
}
