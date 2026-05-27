package vn.blinkpay.crawldata.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.blinkpay.crawldata.dto.device.req.DeviceReqDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceExpiryDateRespDto;
import vn.blinkpay.crawldata.dto.device.resp.DeviceNearExpirationDateDto;
import vn.blinkpay.crawldata.entity.SimExpireResult;
import vn.blinkpay.crawldata.mapper.DeviceExpireMapper;
import vn.blinkpay.crawldata.repository.SimExpireResultRepository;
import vn.blinkpay.crawldata.service.DeviceExpireService;

@Service
@RequiredArgsConstructor
public class DeviceExpireServiceImpl implements DeviceExpireService {
  private final SimExpireResultRepository simExpireResultRepository;
  private final DeviceExpireMapper deviceExpireMapper;
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  @Override
  public List<DeviceNearExpirationDateDto> getExpireNearExpirationDate(
      List<DeviceReqDto> deviceReqDtos) {
    Map<String, SimExpireResult> simMap = getSimMap(deviceReqDtos);
    LocalDate today = LocalDate.now();

    return deviceReqDtos.stream()
        .map(
            req -> {
              SimExpireResult sim = simMap.get(req.iccid());
              LocalDate expiryDate = parseLocalDate(sim != null ? sim.getExpiryDate() : null);
              Integer nearDays = req.nearExpirationDate();
              if (expiryDate == null) {
                return null;
              }
              int threshold = nearDays == null ? 30 : nearDays;
              LocalDate endDate = today.plusDays(threshold);

              if (!expiryDate.isBefore(today) && !expiryDate.isAfter(endDate)) {
                return deviceExpireMapper.toDeviceNearExpirationDateDto(req, expiryDate);
              }
              return null;
            })
        .filter(Objects::nonNull)
        .toList();
  }

  @Override
  public List<DeviceExpiryDateRespDto> getDeviceExpiryDate(List<DeviceReqDto> deviceReqDtos) {
    Map<String, SimExpireResult> simMap = getSimMap(deviceReqDtos);

    return deviceReqDtos.stream()
        .map(
            req -> {
              SimExpireResult sim = simMap.get(req.iccid());
              LocalDate expiryDate = parseLocalDate(sim != null ? sim.getExpiryDate() : null);
              return deviceExpireMapper.toDeviceExpiryDateRespDto(req, expiryDate);
            })
        .toList();
  }

  private LocalDate parseLocalDate(String value) {
    return (value == null || value.isBlank()) ? null : LocalDate.parse(value, DATE_FORMATTER);
  }

  private Map<String, SimExpireResult> getSimMap(List<DeviceReqDto> deviceReqDtos) {
    List<String> iccids = deviceReqDtos.stream().map(DeviceReqDto::iccid).distinct().toList();

    return simExpireResultRepository.findByIccidIn(iccids).stream()
        .collect(Collectors.toMap(SimExpireResult::getIccid, Function.identity()));
  }
}
