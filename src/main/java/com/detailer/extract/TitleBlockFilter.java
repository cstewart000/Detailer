package com.detailer.extract;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Heuristics to drop title blocks, borders, and sheet furniture. */
public final class TitleBlockFilter {
  private static final Set<String> LAYER_HINTS = Set.of(
      "title", "tblock", "tb", "border", "sheet", "frame", "rev", "revision",
      "stamp", "viewport", "defpoints", "plot", "anno-title");

  private static final Pattern TEXT_HINT = Pattern.compile(
      "(?i)\\b(drawn by|checked by|approved|revision|sheet\\s*\\d|dwg\\.?\\s*no|scale\\s*:|"
          + "project\\s*no|client|title\\s*block|date\\s*:)\\b");

  private TitleBlockFilter() {}

  public static boolean isTitleLayer(String layer) {
    if (layer == null || layer.isBlank()) {
      return false;
    }
    String n = layer.toLowerCase(Locale.ROOT);
    for (String hint : LAYER_HINTS) {
      if (n.equals(hint) || n.contains(hint) || n.startsWith("a-anno") && n.contains("title")) {
        return true;
      }
    }
    return false;
  }

  public static boolean looksLikeTitleText(String text) {
    return text != null && TEXT_HINT.matcher(text).find();
  }

  public static boolean keepEntity(String layer, String text) {
    if (isTitleLayer(layer)) {
      return false;
    }
    return !looksLikeTitleText(text);
  }
}
