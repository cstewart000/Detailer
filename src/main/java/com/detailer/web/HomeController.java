package com.detailer.web;

import com.detailer.domain.Detail;
import com.detailer.service.SearchService;
import com.detailer.service.UploadService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {
  private static final Logger log = LoggerFactory.getLogger(HomeController.class);
  private final UploadService uploads;
  private final SearchService search;

  public HomeController(UploadService uploads, SearchService search) {
    this.uploads = uploads;
    this.search = search;
  }

  @GetMapping("/")
  public String home(Model model, @RequestParam(required = false) String q) {
    List<Detail> results = search.search(q);
    model.addAttribute("q", q == null ? "" : q);
    model.addAttribute("results", results);
    return "index";
  }

  @PostMapping("/upload")
  public String upload(@RequestParam("file") MultipartFile file, RedirectAttributes ra) {
    try {
      var source = uploads.upload(file);
      ra.addFlashAttribute("message",
          "Uploaded " + source.getOriginalName() + " → " + source.getMessage());
      log.info("Web upload complete {}", source.getId());
    } catch (Exception e) {
      ra.addFlashAttribute("error", e.getMessage());
      log.warn("Web upload failed: {}", e.getMessage());
    }
    return "redirect:/";
  }
}
