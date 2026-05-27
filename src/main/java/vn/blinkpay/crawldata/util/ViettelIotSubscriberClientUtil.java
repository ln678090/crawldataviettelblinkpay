package vn.blinkpay.crawldata.util;

import com.fasterxml.jackson.databind.JsonNode;
import vn.blinkpay.crawldata.dto.privatedto.DetailFallback;
import vn.blinkpay.crawldata.exception.RateLimitException;

public class ViettelIotSubscriberClientUtil {

  public static void throwIfRateLimited(String isdn, JsonNode content) {
    String errCode = ViettelIotMessageSupport.textOrNull(content, "errCode");
    String description = ViettelIotMessageSupport.textOrNull(content, "description");

    if ("-8".equals(errCode)
        || (description != null && description.toLowerCase().contains("vuot qua nguong tps"))) {
      throw new RateLimitException("Detail API rate limited for isdn=" + isdn);
    }
  }

  public static DetailFallback parseDetailFallback(JsonNode content) {
    JsonNode infos = content.path("infos");

    String expireDate = resolveExpireDate(content, infos);
    Boolean hasDataPackage = resolveHasDataPackage(content, infos);

    return new DetailFallback(
        ViettelIotMessageSupport.sanitizeExpireDate(expireDate), hasDataPackage);
  }

  public static String resolveExpireDate(JsonNode content, JsonNode infos) {
    if (infos.isArray() && infos.size() > 0) {
      String expDate = ViettelIotMessageSupport.textOrNull(infos.get(0), "expDate");
      String parsed = ViettelIotMessageSupport.fromDashDateTime(expDate);
      if (parsed != null) {
        return parsed;
      }
    }

    String expireTime = ViettelIotMessageSupport.textOrNull(content, "expireTime");
    String fromIso = ViettelIotMessageSupport.fromIso(expireTime);
    if (fromIso != null) {
      return fromIso;
    }

    String message = ViettelIotMessageSupport.textOrNull(content, "message");
    return ViettelIotMessageSupport.extractExpireDateFromMessage(message);
  }

  public static Boolean resolveHasDataPackage(JsonNode content, JsonNode infos) {
    if (infos.isArray() && infos.size() > 0) {
      return true;
    }

    String message = ViettelIotMessageSupport.textOrNull(content, "message");
    if (message != null && !message.isBlank()) {
      return !ViettelIotMessageSupport.isNoDataPackageMessage(message);
    }

    return null;
  }
}
