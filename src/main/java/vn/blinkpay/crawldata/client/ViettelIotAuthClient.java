package vn.blinkpay.crawldata.client;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import vn.blinkpay.crawldata.config.key.ViettelIotProperties;

@Component
@RequiredArgsConstructor
public class ViettelIotAuthClient {

  private final RestClient restClient;
  private final ViettelIotProperties props;

  public String loginAndGetCookie() {
    restClient
        .get()
        .uri(props.getLoginUrl())
        .header(HttpHeaders.USER_AGENT, "Mozilla/5.0")
        .retrieve()
        .toBodilessEntity();

    var form = new LinkedMultiValueMap<String, String>();
    form.add("username", props.getUsername());
    form.add("password", props.getPassword());

    var response =
        restClient
            .post()
            .uri(props.getLoginUrl())
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .header(HttpHeaders.ORIGIN, props.getBaseUrl())
            .header(HttpHeaders.REFERER, props.getLoginUrl())
            .header(HttpHeaders.USER_AGENT, "Mozilla/5.0")
            .body(form)
            .retrieve()
            .toEntity(String.class);

    List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
    if (cookies == null || cookies.isEmpty()) {
      throw new IllegalStateException("Không lấy được cookie sau khi login");
    }

    return cookies.stream()
        .map(it -> it.split(";", 2)[0])
        .reduce((a, b) -> a + "; " + b)
        .orElse("");
  }
}
