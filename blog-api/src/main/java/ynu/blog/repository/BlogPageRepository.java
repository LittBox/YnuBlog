package ynu.blog.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ynu.blog.entity.Blog;

public interface BlogPageRepository extends JpaRepository<Blog, Long> {
	@EntityGraph(attributePaths = "category")
	@Query("select b from Blog b where (:title = '' or lower(b.title) like lower(concat('%', :title, '%'))) and (:categoryId is null or b.category.id = :categoryId)")
	Page<Blog> findAdminPage(@Param("title") String title, @Param("categoryId") Long categoryId, Pageable pageable);

	@EntityGraph(attributePaths = "category")
	@Query("select b from Blog b where b.published = true")
	Page<Blog> findPublishedPage(Pageable pageable);

	@EntityGraph(attributePaths = "category")
	@Query("select b from Blog b where b.published = true and b.category.name = :categoryName")
	Page<Blog> findPublishedPageByCategory(@Param("categoryName") String categoryName, Pageable pageable);

	@EntityGraph(attributePaths = "category")
	@Query("select distinct b from Blog b join b.tags t where b.published = true and t.name = :tagName")
	Page<Blog> findPublishedPageByTag(@Param("tagName") String tagName, Pageable pageable);
}
