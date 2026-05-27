package vn.blinkpay.crawldata.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ExpireDateExtractor {

  private static final Pattern EXPIRE_PATTERN =
      Pattern.compile("han\\s+dung\\s+den.*?(\\d{2}/\\d{2}/\\d{4})", Pattern.CASE_INSENSITIVE);

  private static final Pattern ANY_DATE_PATTERN = Pattern.compile("(\\d{2}/\\d{2}/\\d{4})");

  private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final DateTimeFormatter OUTPUT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private ExpireDateExtractor() {}

  public static String extractExpireDate(String info, String description, String message) {
    return findDate(info)
        .or(() -> findDate(message))
        .or(() -> findDate(description))
        .map(date -> date.format(OUTPUT))
        .orElse(null);
  }

  private static Optional<LocalDate> findDate(String rawText) {
    String text = TextNormalizer.normalize(rawText);
    if (text == null || text.isBlank()) {
      return Optional.empty();
    }

    LocalDate exactExpireDate = findFirst(text, EXPIRE_PATTERN);
    if (exactExpireDate != null) {
      return Optional.of(exactExpireDate);
    }

    LocalDate lastDate = findLast(text, ANY_DATE_PATTERN);
    return Optional.ofNullable(lastDate);
  }

  private static LocalDate findFirst(String text, Pattern pattern) {
    Matcher matcher = pattern.matcher(text);
    if (matcher.find()) {
      try {
        return LocalDate.parse(matcher.group(1), INPUT);
      } catch (Exception ignored) {
      }
    }
    return null;
  }

  private static LocalDate findLast(String text, Pattern pattern) {
    Matcher matcher = pattern.matcher(text);
    LocalDate lastFound = null;

    while (matcher.find()) {
      try {
        lastFound = LocalDate.parse(matcher.group(1), INPUT);
      } catch (Exception ignored) {
      }
    }

    return lastFound;
  }

  public static String extract(String message) {
    if (message == null || message.isBlank()) {
      return null;
    }

    java.util.regex.Matcher matcher =
        java.util.regex.Pattern.compile("(\\d{2}/\\d{2}/\\d{4})").matcher(message);

    if (matcher.find()) {
      return matcher.group(1);
    }

    return null;
  }
}
