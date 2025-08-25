package rs.webshop.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import rs.webshop.kafka.dto.ProductMessage;

@Component
public class ProductEventProducer {

  private final KafkaTemplate<String, ProductMessage> kafkaTemplate;

  public ProductEventProducer(KafkaTemplate<String, ProductMessage> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void sendProductEvent(ProductMessage event) {
    kafkaTemplate.send("product-events", String.valueOf(event.getProductId()), event);
    System.out.println("📤 Sent product event: " + event);
  }
}
