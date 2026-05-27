package vn.blinkpay.crawldata.service;

import java.util.List;
import vn.blinkpay.crawldata.dto.device.req.DeviceReqDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceExpiryDateRespDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceNearExpirationDateDto;

public interface DeviceExpireService {

  List<DeviceNearExpirationDateDto> getExpireNearExpirationDate(List<DeviceReqDto> deviceReqDtos);

  List<DeviceExpiryDateRespDto> getDeviceExpiryDate(List<DeviceReqDto> deviceReqDtos);
}
