package vn.blinkpay.crawldata.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import vn.blinkpay.crawldata.config.key.ViettelIotProperties;
import vn.blinkpay.crawldata.dto.callapi.req.SubscriberListRequest;
import vn.blinkpay.crawldata.dto.callapi.resp.ListApiResponseDto;
import vn.blinkpay.crawldata.dto.privatedto.DetailFallback;
import vn.blinkpay.crawldata.exception.RateLimitException;
import vn.blinkpay.crawldata.util.ViettelIotSubscriberClientUtil;

@Component
@RequiredArgsConstructor
public class ViettelIotSubscriberClient {

  private static final Logger log = LoggerFactory.getLogger(ViettelIotSubscriberClient.class);
  private static final String USER_AGENT = "Mozilla/5.0";
  private static final String XML_HTTP_REQUEST = "XMLHttpRequest";

  private final RestClient restClient;
  private final ViettelIotProperties props;
  private final ObjectMapper objectMapper;

  public ListApiResponseDto fetchListPage(String cookie, int page, int pageSize) {
    SubscriberListRequest payload = buildListPayload(page, pageSize);

    String raw =
        restClient
            .post()
            .uri(props.getListurl2())
            .contentType(MediaType.APPLICATION_JSON)
            .accept(MediaType.APPLICATION_JSON)
            .headers(applyCommonHeaders(cookie))
            .body(payload)
            .retrieve()
            .body(String.class);

    try {
      return objectMapper.readValue(raw, ListApiResponseDto.class);
    } catch (Exception e) {
      throw new RuntimeException("Không parse được response page " + page + ", raw=" + raw, e);
    }
  }

  public int getTotalCount(ListApiResponseDto response) {
    JsonNode content = response.getContent();
    if (content == null || !content.isObject()) {
      return 0;
    }
    return content.path("total").asInt(0);
  }

  @Retryable(
      retryFor = RateLimitException.class,
      maxAttempts = 3,
      backoff = @Backoff(delay = 800, multiplier = 2.0))
  public DetailFallback fetchDetailFallback(String isdn, String cookie) {
    try {
      log.info("Calling detail API for isdn={}", isdn);

      String raw =
          restClient
              .post()
              .uri(props.getDetailUrl())
              .contentType(MediaType.APPLICATION_JSON)
              .accept(MediaType.APPLICATION_JSON)
              .headers(applyCommonHeaders(cookie))
              .body(Map.of("isdn", isdn))
              .retrieve()
              .body(String.class);

      log.info("Detail API raw response for isdn={} => {}", isdn, null);

      JsonNode root = objectMapper.readTree(raw);
      JsonNode content = root.path("content");

      ViettelIotSubscriberClientUtil.throwIfRateLimited(isdn, content);

      if (!root.path("success").asBoolean(false)) {
        log.warn("Detail API success=false for isdn={}, raw={}", isdn, null);
        return null;
      }

      if (content.isMissingNode() || content.isNull()) {
        log.warn("Detail API content missing for isdn={}, raw={}", isdn, null);
        return null;
      }

      return ViettelIotSubscriberClientUtil.parseDetailFallback(content);

    } catch (RateLimitException e) {
      throw e;
    } catch (Exception e) {
      log.warn("Detail API failed for isdn={}", isdn, e);
      return null;
    }
  }

  @Recover
  public DetailFallback recover(RateLimitException e, String isdn, String cookie) {
    log.warn("Detail API retry exhausted for isdn={}, reason={}", isdn, e.getMessage());
    return null;
  }

  private Consumer<HttpHeaders> applyCommonHeaders(String cookie) {
    return headers -> {
      headers.set(HttpHeaders.COOKIE, cookie);
      headers.set(HttpHeaders.ORIGIN, props.getBaseUrl());
      headers.set(HttpHeaders.REFERER, buildSubscriberManageReferer());
      headers.set(HttpHeaders.USER_AGENT, USER_AGENT);
      headers.set("X-Requested-With", XML_HTTP_REQUEST);
    };
  }

  private String buildSubscriberManageReferer() {
    return props.getBaseUrl() + "/telco/subscriberManage/" + props.getUserId();
  }

  private SubscriberListRequest buildListPayload(int page, int pageSize) {
    return new SubscriberListRequest(
        props.getUserId(), "", "", "", "", "", "", "", "1", "", "", "", "", page, pageSize);
  }
}
