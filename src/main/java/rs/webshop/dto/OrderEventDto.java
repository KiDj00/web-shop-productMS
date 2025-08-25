package rs.webshop.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderEventDto {

  private Long id;
  private String eventName;
  private String productsJson;
}