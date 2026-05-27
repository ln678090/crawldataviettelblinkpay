package vn.blinkpay.crawldata.mapper;

import java.time.LocalDate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.blinkpay.crawldata.dto.device.req.DeviceReqDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceExpiryDateRespDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceNearExpirationDateDto;

@Mapper(componentModel = "spring")
public interface DeviceExpireMapper {

  @Mapping(target = "deviceId", source = "req.deviceId")
  @Mapping(target = "deviceType", source = "req.deviceType")
  @Mapping(target = "expiryDate", source = "expiryDate")
  DeviceExpiryDateRespDto toDeviceExpiryDateRespDto(DeviceReqDto req, LocalDate expiryDate);

  @Mapping(target = "deviceId", source = "req.deviceId")
  @Mapping(target = "deviceType", source = "req.deviceType")
  @Mapping(target = "nearExpirationDate", source = "expiryDate")
  DeviceNearExpirationDateDto toDeviceNearExpirationDateDto(DeviceReqDto req, LocalDate expiryDate);
}
