package rs.webshop.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import rs.webshop.domain.Category;
import rs.webshop.dto.category.CategoryInfo;
import rs.webshop.dto.category.CategoryResult;
import rs.webshop.dto.category.CreateCategoryCmd;
import rs.webshop.dto.category.CreateCategoryWithProductsCmd;
import rs.webshop.dto.category.UpdateCategoryCmd;
import rs.webshop.dto.category.UpdateCategoryWithProductsCmd;
import rs.webshop.dto.product.CategoryDto;

@Mapper
public interface CategoryMapper {

  CategoryMapper INSTANCE = Mappers.getMapper(CategoryMapper.class);

  Category createCategoryCmdToCategory(CreateCategoryCmd cmd);

  Category createCategoryWithProductsCmdToCategory(CreateCategoryWithProductsCmd cmd);

  List<CategoryResult> listCategoryToListCategoryResult(List<Category> categories);

  CategoryInfo categoryToCategoryInfo(Category category);

  void updateCategoryCmdToCategory(@MappingTarget Category category, UpdateCategoryCmd cmd);

  void updateCategoryWithProductsCmdToCategory(@MappingTarget Category category,
      UpdateCategoryWithProductsCmd cmd);

  CreateCategoryCmd categoryToCreateCategoryCmd(Category category);

  Category createCategoryFromCategoryDto(CategoryDto categoryDto);
}
