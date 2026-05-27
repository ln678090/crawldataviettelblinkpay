package vn.blinkpay.crawldata.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sim_iccid_serial")
@Getter
@Setter
public class SimIccidSerial {

  @Id
  @Column(name = "iccid", nullable = false, unique = true, length = 64)
  private String iccid;

  @Column(name = "serial_number", nullable = false, length = 64)
  private String serialNumber;
}
