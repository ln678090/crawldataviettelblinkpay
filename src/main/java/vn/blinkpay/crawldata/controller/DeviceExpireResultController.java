package vn.blinkpay.crawldata.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.blinkpay.crawldata.dto.device.req.DeviceReqDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceExpiryDateRespDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceNearExpirationDateDto;
import vn.blinkpay.crawldata.service.DeviceExpireService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/device")
public class DeviceExpireResultController {

  private final DeviceExpireService deviceExpireService;

  @PostMapping("/v1/device-expire-expiry-date")
  public List<DeviceExpiryDateRespDto> getDeviceExpireExpiryDate(
      @RequestBody @NotEmpty(message = "device list must not be empty")
          List<@Valid DeviceReqDto> deviceReqDtos) {
    return deviceExpireService.getDeviceExpiryDate(deviceReqDtos);
  }

  @PostMapping("/v1/device-expire-near-expiration-date")
  public List<DeviceNearExpirationDateDto> getDeviceExpireNearExpirationDate(
      @RequestBody @NotEmpty(message = "device list must not be empty")
          List<@Valid DeviceReqDto> deviceReqDtos) {
    return deviceExpireService.getExpireNearExpirationDate(deviceReqDtos);
  }
}
