package vn.blinkpay.crawldata.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.blinkpay.crawldata.entity.SimIccidSerial;

public interface SimIccidSerialRepository extends JpaRepository<SimIccidSerial, String> {
  Optional<SimIccidSerial> findByIccid(String iccid);
}
