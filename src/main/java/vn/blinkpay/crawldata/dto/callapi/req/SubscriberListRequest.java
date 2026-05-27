package vn.blinkpay.crawldata.dto.callapi.req;

public record SubscriberListRequest(
    String userId,
    String isdn,
    String serial,
    String idNo,
    String accountId,
    String payType,
    String productCode,
    String actStatus,
    String status,
    String fromStaDatetime,
    String toStaDatetime,
    String fromActiveDatetime,
    String toActiveDatetime,
    int page,
    int pageSize) {}
