package vn.blinkpay.crawldata.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.blinkpay.crawldata.entity.SimIccidSerial;

@Mapper(componentModel = "spring")
public interface SimIccidSerialMapper {

  @Mapping(target = "iccid", source = "iccid")
  @Mapping(target = "serialNumber", source = "serialNumber")
  SimIccidSerial toEntity(String iccid, String serialNumber);
}
