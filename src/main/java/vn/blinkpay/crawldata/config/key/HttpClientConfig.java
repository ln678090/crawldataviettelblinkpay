package vn.blinkpay.crawldata.config.key;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {
  @Bean
  RestClient restClient(RestClient.Builder builder) {
    HttpClient httpClient =
        HttpClient.newBuilder()
            // .connectTimeout(Duration.ofSeconds(20))
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    return builder.requestFactory(new JdkClientHttpRequestFactory(httpClient)).build();
  }
}
