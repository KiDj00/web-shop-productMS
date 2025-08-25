package rs.webshop.dao;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Repository;
import rs.webshop.domain.Product;

@Repository
public interface ProductDAO extends AbstractDAO<Product, Long> {

  List<Product> findProductByName(String name);

  List<Product> findProductByPrice(BigDecimal price);

  List<Product> findProductByQuantity(int quantity);

  List<Product> findProductByCategory(String categoryName);

  Product findById(Long id);
}
