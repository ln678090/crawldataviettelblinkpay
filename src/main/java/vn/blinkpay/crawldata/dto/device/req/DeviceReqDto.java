package vn.blinkpay.crawldata.dto.device.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import vn.blinkpay.crawldata.dto.device.DeviceType;

public record DeviceReqDto(
    @Size(min = 1, max = 100, message = "deviceId is between 1 and 100 characters")
        @NotBlank(message = "deviceId not null")
        String deviceId,
    DeviceType deviceType,
    @PositiveOrZero(message = "nearExpirationDate must be greater than or equal to 0")
        Integer nearExpirationDate,
    @Size(min = 1, max = 100, message = "iccid is between 1 and 100 characters")
        @NotBlank(message = "iccid not null")
        String iccid) {}
