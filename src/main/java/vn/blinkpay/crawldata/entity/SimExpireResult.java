package vn.blinkpay.crawldata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sim_expire_result")
@Getter
@Setter
public class SimExpireResult {

  @Id
  @Column(name = "iccid", nullable = false, length = 25)
  private String iccid;

  @Column(name = "expiry_date", length = 20)
  private String expiryDate;

  @Column(name = "is_expired")
  private Boolean isExpired;

  @Column(name = "last_crawled")
  private OffsetDateTime lastCrawled;
}
