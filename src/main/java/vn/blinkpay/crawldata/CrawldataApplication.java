package vn.blinkpay.crawldata;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.retry.annotation.EnableRetry;
import vn.blinkpay.crawldata.config.key.ViettelIotProperties;

@EnableConfigurationProperties(ViettelIotProperties.class)
@SpringBootApplication
@EnableRetry
public class CrawldataApplication {

  public static void main(String[] args) {
    SpringApplication.run(CrawldataApplication.class, args);
  }
}
