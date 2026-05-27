package vn.blinkpay.crawldata.dto.device.resp;

import java.time.LocalDate;
import vn.blinkpay.crawldata.dto.device.DeviceType;

public record DeviceExpiryDateRespDto(
    String deviceId, DeviceType deviceType, LocalDate expiryDate) {}
