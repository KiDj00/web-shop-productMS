package rs.webshop.job;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import rs.webshop.dto.OrderEventDto;
import rs.webshop.exception.ServiceException;
import rs.webshop.service.ProductService;

@Component
public class ProductJob {

  private final RestTemplate restTemplate;
  private final ProductService productService;

  @Value("${keycloak.token-uri}")
  private String tokenUri;

  @Value("${keycloak.client-id}")
  private String clientId;

  @Value("${keycloak.client-secret}")
  private String clientSecret;

  @Value("${orderms.url}")
  private String orderMsUrl;

  @Autowired
  public ProductJob(RestTemplate restTemplate, ProductService productService) {
    this.restTemplate = restTemplate;
    this.productService = productService;
  }

  @Scheduled(fixedDelay = 5000)
  public void processPendingEvents() {
    try {
      // Dobij token od Keycloak-a
      String accessToken = getAccessToken();

      // Pozovi /events/pending sa tokenom
      HttpHeaders headers = new HttpHeaders();
      headers.setBearerAuth(accessToken);

      HttpEntity<Void> entity = new HttpEntity<>(headers);

      ResponseEntity<List<OrderEventDto>> response = restTemplate.exchange(
          orderMsUrl + "/events/pending",
          HttpMethod.GET,
          entity,
          new ParameterizedTypeReference<>() {
          }
      );

      List<OrderEventDto> events = response.getBody();
      if (events == null || events.isEmpty()) {
        return;
      }

      // Obradi svaki event
      for (OrderEventDto event : events) {
        try {
          productService.processOrderEvent(event);

          // potvrdi event Checkout servisu
          HttpEntity<Void> completeEntity = new HttpEntity<>(headers);
          restTemplate.exchange(
              orderMsUrl + "/events/" + event.getId() + "/complete",
              HttpMethod.POST,
              completeEntity,
              Void.class
          );

        } catch (ServiceException e) {
          System.err.println("Greška pri obradi eventa " + event.getId() + ": " + e.getMessage());
        }
      }

    } catch (Exception e) {
      System.err.println("Greška pri dobavljanju tokena ili pozivu OrderMS-a: " + e.getMessage());
    }
  }

  private String getAccessToken() {
    MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
    formData.add("grant_type", "client_credentials");
    formData.add("client_id", clientId);
    formData.add("client_secret", clientSecret);

    var tokenResponse = restTemplate.postForObject(tokenUri, formData, java.util.Map.class);

    return (String) tokenResponse.get("access_token");
  }
}
