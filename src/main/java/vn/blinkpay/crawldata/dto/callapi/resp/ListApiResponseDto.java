package vn.blinkpay.crawldata.dto.callapi.resp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ListApiResponseDto {
  private JsonNode content;
  private Integer status;
  private Boolean success;
  private String resultString;
  private String errorString;
}
