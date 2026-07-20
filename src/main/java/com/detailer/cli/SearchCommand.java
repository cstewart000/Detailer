package com.detailer.cli;

import com.detailer.domain.Detail;
import com.detailer.service.SearchService;
import java.util.List;
import java.util.concurrent.Callable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Component
@Command(name = "search", description = "Search details by query or tag")
public class SearchCommand implements Callable<Integer> {
  private static final Logger log = LoggerFactory.getLogger(SearchCommand.class);
  private final SearchService search;

  @Parameters(index = "0", arity = "0..1", description = "Free-text query")
  private String query;

  @Option(names = "--tag", description = "Tag filter")
  private String tag;

  public SearchCommand(SearchService search) {
    this.search = search;
  }

  @Override
  public Integer call() {
    log.info("CLI search q={} tag={}", query, tag);
    List<Detail> hits = tag != null ? search.searchByTag(tag) : search.search(query);
    if (hits.isEmpty()) {
      System.out.println("No matches");
      return 0;
    }
    hits.forEach(d -> System.out.printf("%s | %s | tags=%s | %s%n",
        d.getId(), d.getTitle(), d.getTags(), d.getDxfPath()));
    return 0;
  }
}
