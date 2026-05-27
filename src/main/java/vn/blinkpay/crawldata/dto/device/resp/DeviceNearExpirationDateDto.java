package vn.blinkpay.crawldata.dto.device.resp;

import java.time.LocalDate;
import vn.blinkpay.crawldata.dto.device.DeviceType;

public record DeviceNearExpirationDateDto(
    String deviceId, DeviceType deviceType, LocalDate nearExpirationDate) {}
