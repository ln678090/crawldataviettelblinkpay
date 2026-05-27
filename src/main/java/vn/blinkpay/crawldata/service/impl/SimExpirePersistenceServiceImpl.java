package vn.blinkpay.crawldata.service.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;
import vn.blinkpay.crawldata.entity.SimExpireResult;
import vn.blinkpay.crawldata.mapper.SimExpireResultMapper;
import vn.blinkpay.crawldata.repository.SimExpireResultRepository;
import vn.blinkpay.crawldata.service.SimExpirePersistenceService;
import vn.blinkpay.crawldata.service.ViettelIotSubscriberListService;

@Service
@RequiredArgsConstructor
public class SimExpirePersistenceServiceImpl implements SimExpirePersistenceService {

  private final ViettelIotSubscriberListService iotSubscriberListService;
  private final SimExpireResultRepository simExpireResultRepository;
  private final SimExpireResultMapper simExpireResultMapper;

  @PersistenceContext private EntityManager entityManager;

  @Override
  @Transactional
  public int crawlAndSave() {
    List<SimExpireResultdto> results = iotSubscriberListService.getSimExpireResults();

    List<SimExpireResultdto> filtered =
        results.stream().filter(it -> Boolean.TRUE.equals(it.hasDataPackage())).toList();

    int batchSize = 50;
    int count = 0;

    for (SimExpireResultdto item : filtered) {
      SimExpireResult entity =
          simExpireResultRepository.findById(item.serial()).orElseGet(SimExpireResult::new);

      simExpireResultMapper.updateEntityFromDto(item, entity);

      simExpireResultRepository.save(entity);
      count++;

      if (count % batchSize == 0) {
        entityManager.flush();
        entityManager.clear();
      }
    }

    entityManager.flush();
    entityManager.clear();
    return count;
  }
}
