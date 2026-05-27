package vn.blinkpay.crawldata.util;

import java.text.Normalizer;

public final class TextNormalizer {

  private TextNormalizer() {}

  public static String normalize(String text) {
    if (text == null) {
      return null;
    }

    String cleaned =
        text.replaceAll("<[^>]+>", " ")
            .replace("\\n", " ")
            .replace("\\r", " ")
            .replace("\\t", " ")
            .replace("\n", " ")
            .replace("\r", " ")
            .replace("\t", " ")
            .replace("&nbsp;", " ")
            .trim();

    String noAccent =
        Normalizer.normalize(cleaned, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
            .replace('đ', 'd')
            .replace('Đ', 'D');

    return noAccent.replaceAll("\\s+", " ").trim().toLowerCase();
  }
}
