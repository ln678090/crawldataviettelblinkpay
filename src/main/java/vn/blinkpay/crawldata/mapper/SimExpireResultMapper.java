package vn.blinkpay.crawldata.mapper;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import vn.blinkpay.crawldata.dto.callapidetail.resp.SimExpireResultdto;
import vn.blinkpay.crawldata.dto.device.req.DeviceReqDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceExpiryDateRespDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceNearExpirationDateDto;
import vn.blinkpay.crawldata.entity.SimExpireResult;

@Mapper(componentModel = "spring")
public interface SimExpireResultMapper {

  @Mapping(target = "iccid", source = "serial")
  @Mapping(target = "expiryDate", source = "expireDate")
  @Mapping(target = "isExpired", source = "isExpired")
  @Mapping(target = "lastCrawled", source = "fetchedAt")
  SimExpireResult toEntity(SimExpireResultdto source);

  List<SimExpireResult> toEntities(List<SimExpireResultdto> source);

  @Mapping(target = "deviceId", source = "req.deviceId")
  @Mapping(target = "deviceType", source = "req.deviceType")
  @Mapping(target = "expiryDate", source = "expiryDate")
  DeviceExpiryDateRespDto toDeviceExpiryDateRespDto(DeviceReqDto req, LocalDate expiryDate);

  @Mapping(target = "deviceId", source = "req.deviceId")
  @Mapping(target = "deviceType", source = "req.deviceType")
  @Mapping(target = "nearExpirationDate", source = "expiryDate")
  DeviceNearExpirationDateDto toDeviceNearExpirationDateDto(DeviceReqDto req, LocalDate expiryDate);

  @Mapping(target = "iccid", source = "serial")
  @Mapping(target = "expiryDate", source = "expireDate")
  @Mapping(target = "isExpired", source = "isExpired")
  @Mapping(target = "lastCrawled", source = "fetchedAt")
  void updateEntityFromDto(SimExpireResultdto source, @MappingTarget SimExpireResult target);

  default OffsetDateTime map(String value) {
    return value == null || value.isBlank() ? null : OffsetDateTime.parse(value);
  }
}
