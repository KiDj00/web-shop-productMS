package rs.webshop.dto.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProductQuantity {

  @JsonProperty("productId")
  public Long productId;
  @JsonProperty("quantity")
  public Integer quantity;
}