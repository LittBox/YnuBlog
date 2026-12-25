package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ynu.blog.entity.Category;

import java.util.List;

public interface CategoryService {
	List<Category> getCategoryList();

	Page<Category> getCategoryPage(Pageable pageable);

	List<Category> getCategoryNameList();

	void saveCategory(Category category);

	Category getCategoryById(Long id);

	Category getCategoryByName(String name);

	void deleteCategoryById(Long id);

	void updateCategory(Category category);
}
