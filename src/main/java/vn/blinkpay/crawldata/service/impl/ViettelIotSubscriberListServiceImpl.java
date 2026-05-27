package vn.blinkpay.crawldata.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.blinkpay.crawldata.client.ViettelIotAuthClient;
import vn.blinkpay.crawldata.client.ViettelIotSubscriberClient;
import vn.blinkpay.crawldata.config.key.ViettelIotProperties;
import vn.blinkpay.crawldata.dto.callapi.resp.ListApiResponseDto;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;
import vn.blinkpay.crawldata.dto.privatedto.DetailFallback;
import vn.blinkpay.crawldata.service.ViettelIotSubscriberListService;
import vn.blinkpay.crawldata.util.ViettelIotMessageSupport;

@Service
@RequiredArgsConstructor
public class ViettelIotSubscriberListServiceImpl implements ViettelIotSubscriberListService {

  private final ViettelIotAuthClient authClient;
  private final ViettelIotSubscriberClient subscriberClient;

  private final ViettelIotProperties props;

  @Override
  public List<SimExpireResultdto> getSimExpireResults() {
    String cookie = authClient.loginAndGetCookie();

    int configuredPageSize = props.getPageSize();
    int pageSize = configuredPageSize <= 0 ? 1000 : Math.min(configuredPageSize, 1000);

    ListApiResponseDto firstPage = subscriberClient.fetchListPage(cookie, 1, pageSize);
    validate(firstPage);

    int totalCount = subscriberClient.getTotalCount(firstPage);
    int totalPages = (int) Math.ceil((double) totalCount / pageSize);

    List<SimExpireResultdto> result = new ArrayList<>(Math.max(totalCount, 16));
    addResults(result, firstPage, cookie);

    for (int page = 2; page <= totalPages; page++) {
      ListApiResponseDto nextPage = subscriberClient.fetchListPage(cookie, page, pageSize);
      validate(nextPage);
      addResults(result, nextPage, cookie);
    }

    return result;
  }

  private void addResults(
      List<SimExpireResultdto> result, ListApiResponseDto response, String cookie) {
    JsonNode list = response.getContent().path("data");
    if (!list.isArray()) {
      return;
    }

    for (JsonNode item : list) {
      String serial = ViettelIotMessageSupport.textOrNull(item, "serial");
      String isdn = ViettelIotMessageSupport.textOrNull(item, "isdn");
      String message = ViettelIotMessageSupport.textOrNull(item.path("dataPackageInfo"), "message");

      Boolean hasDataPackage = ViettelIotMessageSupport.resolveHasDataPackage(message);
      String expireDate = ViettelIotMessageSupport.extractExpireDateFromMessage(message);

      if (isdn != null && (message == null || (hasDataPackage == null && expireDate == null))) {
        DetailFallback detail = subscriberClient.fetchDetailFallback(isdn, cookie);
        if (detail != null) {
          if (expireDate == null) {
            expireDate = ViettelIotMessageSupport.sanitizeExpireDate(detail.expireDate());
          }
          if (hasDataPackage == null) {
            hasDataPackage = detail.hasDataPackage();
          }
        }
      }

      result.add(ViettelIotMessageSupport.toSimExpireResult(serial, expireDate, hasDataPackage));
    }
  }

  private void validate(ListApiResponseDto response) {
    if (response == null) {
      throw new IllegalStateException("Response null");
    }
    if (!Boolean.TRUE.equals(response.getSuccess())) {
      throw new IllegalStateException("Call API thất bại: " + response.getResultString());
    }
    if (response.getContent() == null) {
      throw new IllegalStateException("Content null");
    }
  }
}
