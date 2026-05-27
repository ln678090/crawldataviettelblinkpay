package vn.blinkpay.crawldata.config.key;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "viettel.iot")
public class ViettelIotProperties {
  private String baseUrl;
  private String loginUrl;
  private String listUrl;
  private String listurl2;
  private String detailUrl;
  private String username;
  private String password;
  private String userId;
  private int pageSize = 500;
  private int concurrency = 8;
  private long minDelayMs = 150;
}
