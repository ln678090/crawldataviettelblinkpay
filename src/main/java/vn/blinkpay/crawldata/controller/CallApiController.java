package vn.blinkpay.crawldata.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;
import vn.blinkpay.crawldata.service.SimExpirePersistenceService;
import vn.blinkpay.crawldata.service.ViettelIotSubscriberListService;

@RestController
@RequestMapping("/api/call")
@RequiredArgsConstructor
public class CallApiController {

  private final ViettelIotSubscriberListService iotSubscriberListService;
  private final SimExpirePersistenceService simExpirePersistenceService;

  @GetMapping("/viettelv2")
  public List<SimExpireResultdto> get() {
    return iotSubscriberListService.getSimExpireResults();
  }

  @PostMapping("/crawl-and-save")
  public ResponseEntity<String> crawlAndSave() {
    int saved = simExpirePersistenceService.crawlAndSave();
    return ResponseEntity.ok("Saved/updated " + saved + " records");
  }
}
