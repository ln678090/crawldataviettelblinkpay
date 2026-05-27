package vn.blinkpay.crawldata.util;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class ExpireStatusResolver {

  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

  private ExpireStatusResolver() {}

  public static Boolean resolve(String expireDate) {
    if (expireDate == null || expireDate.isBlank()) {
      return null;
    }

    LocalDate expire = LocalDate.parse(expireDate, DATE_FORMAT);
    LocalDate today = LocalDate.now(ZONE);

    return expire.isBefore(today);
  }
}
