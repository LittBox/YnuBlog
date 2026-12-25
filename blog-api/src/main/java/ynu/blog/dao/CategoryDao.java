package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ynu.blog.entity.Category;

import java.util.List;

/**
 * @Description: 博客分类持久层接口
 */

public interface CategoryDao extends JpaRepository<Category, Long> {


	// 查询分类名称列表
	@Query("SELECT c FROM Category c")
	List<Category> getCategoryNameList();

    Category getCategoryByName(String name);
}
