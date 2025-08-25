package rs.webshop.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.webshop.dao.ProductDAO;
import rs.webshop.domain.Product;
import rs.webshop.dto.OrderEventDto;
import rs.webshop.dto.product.CreateProductCmd;
import rs.webshop.dto.product.ProductInfo;
import rs.webshop.dto.product.ProductQuantity;
import rs.webshop.dto.product.ProductResult;
import rs.webshop.dto.product.UpdateProductCmd;
import rs.webshop.exception.DAOException;
import rs.webshop.exception.ErrorCode;
import rs.webshop.exception.ServiceException;
import rs.webshop.kafka.dto.ProductMessage;
import rs.webshop.mapper.ProductMapper;
import rs.webshop.service.ProductService;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

  private final static Logger LOGGER = LoggerFactory.getLogger(ProductServiceImpl.class);

  private final ProductDAO productDAO;
  private final ObjectMapper mapper;
  private final KafkaTemplate<String, ProductMessage> kafkaTemplate;

  private static final String PRODUCT_TOPIC = "product-events";

  public ProductServiceImpl(ProductDAO productDAO,
      ObjectMapper mapper,
      KafkaTemplate<String, ProductMessage> kafkaTemplate) {
    this.productDAO = productDAO;
    this.mapper = mapper;
    this.kafkaTemplate = kafkaTemplate;
  }

  private void publishProductEvent(String action, Product product) {
    try {
      ProductMessage event = new ProductMessage(
          product.getId(),
          product.getName(),
          product.getDescription(),
          action,
          product.getQuantity(),
          product.getPrice()
      );
      kafkaTemplate.send(PRODUCT_TOPIC, event.getProductId().toString(), event);
      LOGGER.info("📢 Published {} event for product: {}", action, product.getId());
    } catch (Exception e) {
      LOGGER.error("❌ Failed to publish Kafka event for product {}", product.getId(), e);
    }
  }

  @Override
  public Product save(CreateProductCmd cmd) throws ServiceException {
    final Product product = ProductMapper.INSTANCE.createProductCmdToProduct(cmd);

    try {
      Product saved = productDAO.save(product);
      publishProductEvent("CREATE", saved);
      return saved;
    } catch (DAOException e) {
      LOGGER.error(null, e);
      throw new ServiceException(ErrorCode.ERR_GEN_001, "Saving of product failed!", e);
    }
  }

  @Override
  public List<ProductResult> findAll() {
    return ProductMapper.INSTANCE.listProductToListProductResult(productDAO.findAll());
  }

  @Override
  public ProductInfo findById(Long id) {
    return ProductMapper.INSTANCE.productToProductInfo(productDAO.findOne(id));
  }

  @Override
  public void update(UpdateProductCmd cmd) throws ServiceException {
    Product product;
    try {
      product = productDAO.findOne(cmd.getId());
      if (product == null) {
        throw new ServiceException(ErrorCode.ERR_GEN_002);
      }

      ProductMapper.INSTANCE.updateProductCmdToProduct(product, cmd);
      productDAO.update(product);

      publishProductEvent("UPDATE", product);
    } catch (DAOException e) {
      LOGGER.error(null, e);
      throw new ServiceException(ErrorCode.ERR_GEN_001, "Update of product failed!", e);
    }
  }

  @Override
  public void delete(Long id) throws ServiceException {
    Product product = productDAO.findOne(id);
    if (product != null) {
      try {
        productDAO.delete(product);
        publishProductEvent("DELETE", product);
      } catch (DAOException e) {
        LOGGER.error(null, e);
        throw new ServiceException(ErrorCode.ERR_GEN_001, "Delete of product failed!", e);
      }
    }
  }

  @Override
  public List<ProductResult> findByName(String name) throws ServiceException {
    return ProductMapper.INSTANCE.listProductToListProductResult(
        productDAO.findProductByName(name));
  }

  @Override
  public List<ProductResult> findByPrice(BigDecimal price) throws ServiceException {
    return ProductMapper.INSTANCE.listProductToListProductResult(
        productDAO.findProductByPrice(price));
  }

  @Override
  public List<ProductResult> findByQuantity(int quantity) throws ServiceException {
    return ProductMapper.INSTANCE.listProductToListProductResult(
        productDAO.findProductByQuantity(quantity));
  }

  @Override
  public List<ProductResult> findByCategory(String categoryName) throws ServiceException {
    return ProductMapper.INSTANCE.listProductToListProductResult(
        productDAO.findProductByCategory(categoryName));
  }

  @Override
  @Transactional
  public void processOrderEvent(OrderEventDto event) throws ServiceException {
    try {
      List<ProductQuantity> products = mapper.readValue(
          event.getProductsJson(),
          mapper.getTypeFactory().constructCollectionType(List.class, ProductQuantity.class)
      );

      for (ProductQuantity pq : products) {
        Product product = productDAO.findOne(pq.getProductId());
        if (product != null) {
          int newQuantity = product.getQuantity() - pq.getQuantity();
          product.setQuantity(Math.max(newQuantity, 0));
          productDAO.update(product);
          publishProductEvent("UPDATE", product);
        }
      }
    } catch (Exception e) {
      throw new ServiceException("Error processing Order event", e);
    }
  }
}
