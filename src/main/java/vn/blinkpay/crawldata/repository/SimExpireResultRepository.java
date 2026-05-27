package vn.blinkpay.crawldata.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import vn.blinkpay.crawldata.entity.SimExpireResult;

public interface SimExpireResultRepository extends JpaRepository<SimExpireResult, String> {
  Optional<SimExpireResult> findByIccid(String iccid);

  List<SimExpireResult> findByIccidIn(Collection<String> iccids);
}
