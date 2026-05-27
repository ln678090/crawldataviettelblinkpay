package vn.blinkpay.crawldata.util;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;

public final class ViettelIotMessageSupport {

  private static final DateTimeFormatter STRICT_DDMMYYYY =
      DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

  private static final Pattern DDMMYYYY_PATTERN = Pattern.compile("(\\d{2}/\\d{2}/\\d{4})");

  private ViettelIotMessageSupport() {}

  public static String textOrNull(JsonNode node, String field) {
    JsonNode value = node.path(field);
    if (value.isMissingNode() || value.isNull()) {
      return null;
    }
    String text = value.asText(null);
    return (text == null || text.isBlank()) ? null : text;
  }

  public static Boolean resolveHasDataPackage(String message) {
    if (message == null || message.isBlank()) {
      return null;
    }
    if (isNoDataPackageMessage(message)) {
      return false;
    }
    if (extractExpireDateFromMessage(message) != null) {
      return true;
    }
    return null;
  }

  public static boolean isNoDataPackageMessage(String message) {
    String normalized = TextNormalizer.normalize(message);
    return normalized != null && normalized.contains("khong su dung goi data");
  }

  public static String extractExpireDateFromMessage(String message) {
    if (message == null || message.isBlank()) {
      return null;
    }

    String extracted = ExpireDateExtractor.extract(message);
    if (extracted != null && !extracted.isBlank()) {
      return sanitizeExpireDate(extracted);
    }

    Matcher matcher = DDMMYYYY_PATTERN.matcher(message);
    if (matcher.find()) {
      return sanitizeExpireDate(matcher.group(1));
    }

    return null;
  }

  public static String sanitizeExpireDate(String expireDate) {
    if (expireDate == null || expireDate.isBlank()) {
      return null;
    }

    if ("01/01/0001".equals(expireDate)) {
      return null;
    }

    try {
      LocalDate parsed = LocalDate.parse(expireDate, STRICT_DDMMYYYY);
      if (parsed.getYear() < 2000) {
        return null;
      }
      return expireDate;
    } catch (Exception e) {
      return null;
    }
  }

  public static String fromIso(String isoDateTime) {
    if (isoDateTime == null || isoDateTime.length() < 10) {
      return null;
    }
    try {
      String[] parts = isoDateTime.substring(0, 10).split("-");
      if (parts.length != 3) {
        return null;
      }
      return sanitizeExpireDate(parts[2] + "/" + parts[1] + "/" + parts[0]);
    } catch (Exception e) {
      return null;
    }
  }

  public static String fromDashDateTime(String dashDateTime) {
    if (dashDateTime == null || dashDateTime.length() < 10) {
      return null;
    }
    try {
      return sanitizeExpireDate(dashDateTime.substring(0, 10).replace('-', '/'));
    } catch (Exception e) {
      return null;
    }
  }

  public static SimExpireResultdto toSimExpireResult(
      String serial, String expireDate, Boolean hasDataPackage) {
    Boolean isExpired =
        Boolean.TRUE.equals(hasDataPackage) && expireDate != null
            ? ExpireStatusResolver.resolve(expireDate)
            : null;

    return new SimExpireResultdto(
        serial, expireDate, isExpired, hasDataPackage, OffsetDateTime.now().toString());
  }
}
