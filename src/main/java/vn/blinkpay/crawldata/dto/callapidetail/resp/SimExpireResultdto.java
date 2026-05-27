package vn.blinkpay.crawldata.dto.callapidetail.resp;

public record SimExpireResultdto(
    String serial,
    String expireDate,
    Boolean isExpired,
    Boolean hasDataPackage,
    String fetchedAt) {}
