package rs.webshop.service;

import java.util.List;
import rs.webshop.domain.Category;
import rs.webshop.dto.category.CategoryInfo;
import rs.webshop.dto.category.CategoryResult;
import rs.webshop.dto.category.CreateCategoryCmd;
import rs.webshop.dto.category.CreateCategoryWithProductsCmd;
import rs.webshop.dto.category.UpdateCategoryCmd;
import rs.webshop.dto.category.UpdateCategoryWithProductsCmd;
import rs.webshop.exception.ServiceException;

public interface CategoryService {

  Category save(CreateCategoryCmd cmd) throws ServiceException;

  Category saveWithProducts(CreateCategoryWithProductsCmd cmd) throws ServiceException;

  List<CategoryResult> findAll();

  CategoryInfo findById(Long id);

  void update(UpdateCategoryCmd CategoryDTO) throws ServiceException;

  void updateWithProducts(UpdateCategoryWithProductsCmd CategoryDTO) throws ServiceException;

  void delete(Long id) throws ServiceException;

}
