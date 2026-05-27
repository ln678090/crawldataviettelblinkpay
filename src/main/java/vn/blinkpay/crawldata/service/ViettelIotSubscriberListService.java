package vn.blinkpay.crawldata.service;

import java.util.List;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;

public interface ViettelIotSubscriberListService {
  List<SimExpireResultdto> getSimExpireResults();
}
