package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ynu.blog.entity.Blog;
import ynu.blog.model.dto.BlogView;
import ynu.blog.model.dto.BlogVisibility;
import ynu.blog.model.vo.ArchiveBlog;
import ynu.blog.model.vo.BlogDetail;
import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.CategoryBlogCount;
import ynu.blog.model.vo.NewBlog;
import ynu.blog.model.vo.RandomBlog;
import ynu.blog.model.vo.SearchBlog;

import java.util.List;

/**
 * @Description: 博客文章持久层接口
 */

public interface BlogDao extends JpaRepository<Blog, Long> {

	@Query("SELECT b FROM Blog b LEFT JOIN FETCH b.category c WHERE (:title IS NULL OR :title = '' OR b.title LIKE CONCAT('%',:title,'%')) AND (:categoryId IS NULL OR c.id = :categoryId) ORDER BY b.top DESC,b.createTime DESC")
	List<Blog> getListByTitleAndCategoryId(@Param("title") String title, @Param("categoryId") Integer categoryId);

	default List<SearchBlog> getSearchBlogListByQueryAndIsPublished(String query) {
		return searchEntities(query).stream().map(b -> copy(b, new SearchBlog())).toList();
	}

	default List<Blog> getIdAndTitleList() {
		return idTitles().stream().map(r -> {
			Blog b = new Blog();
			b.setId((Long) r[0]);
			b.setTitle((String) r[1]);
			return b;
		}).toList();
	}

	@Query("SELECT b.id,b.title FROM Blog b ORDER BY b.id DESC")
	List<Object[]> idTitles();

	default List<NewBlog> getNewBlogListByIsPublished() {
		return publishedEntities().stream().map(b -> copy(b, new NewBlog())).toList();
	}

	default List<BlogInfo> getBlogInfoListByIsPublished() {
		return publishedEntities().stream().map(b -> copy(b, new BlogInfo())).toList();
	}

	default List<BlogInfo> getBlogInfoListByCategoryNameAndIsPublished(String categoryName) {
		return findPublishedPageByCategory(categoryName, Pageable.unpaged()).getContent().stream()
				.map(b -> copy(b, new BlogInfo())).toList();
	}

	default List<BlogInfo> getBlogInfoListByTagNameAndIsPublished(String tagName) {
		return findPublishedPageByTag(tagName, Pageable.unpaged()).getContent().stream()
				.map(b -> copy(b, new BlogInfo())).toList();
	}

	@Query(value = "SELECT DISTINCT DATE_FORMAT(create_time,'%Y-%m') AS ym FROM blog WHERE is_published = true ORDER BY ym DESC", nativeQuery = true)
	List<String> getGroupYearMonthByIsPublished();

	default List<ArchiveBlog> getArchiveBlogListByYearMonthAndIsPublished(String yearMonth) {
		return archiveEntities(yearMonth).stream().map(b -> copy(b, new ArchiveBlog())).toList();
	}

	default List<RandomBlog> getRandomBlogListByLimitNumAndIsPublishedAndIsRecommend(Integer limitNum) {
		return randomEntities(limitNum).stream().map(b -> copy(b, new RandomBlog())).toList();
	}

	default List<BlogView> getBlogViewsList() {
		return findAll().stream().map(b -> copy(b, new BlogView())).toList();
	}

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Blog b WHERE b.id = :id")
	int deleteBlogById(@Param("id") Long id);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = "DELETE FROM blog_tag WHERE blog_id = :blogId", nativeQuery = true)
	int deleteBlogTagByBlogId(@Param("blogId") Long blogId);

	@Transactional
	default int saveBlog(ynu.blog.model.dto.Blog blog) {
		Blog entity = copy(blog, new Blog());
		entity.setTags(new java.util.ArrayList<>());
		entity.setId(null);
		saveAndFlush(entity);
		blog.setId(entity.getId());
		return 1;
	}

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query(value = "INSERT INTO blog_tag (blog_id,tag_id) VALUES (:blogId,:tagId)", nativeQuery = true)
	int saveBlogTag(@Param("blogId") Long blogId, @Param("tagId") Long tagId);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Blog b SET b.recommend = :recommend WHERE b.id = :blogId")
	int updateBlogRecommendById(@Param("blogId") Long blogId, @Param("recommend") Boolean recommend);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Blog b SET b.published = :#{#bv.published}, b.password = :#{#bv.password}, b.appreciation = :#{#bv.appreciation}, b.commentEnabled = :#{#bv.commentEnabled} WHERE b.id = :blogId")
	int updateBlogVisibilityById(@Param("blogId") Long blogId, @Param("bv") BlogVisibility bv);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Blog b SET b.top = :top WHERE b.id = :blogId")
	int updateBlogTopById(@Param("blogId") Long blogId, @Param("top") Boolean top);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Blog b SET b.views = :views WHERE b.id = :blogId")
	int updateViews(@Param("blogId") Long blogId, @Param("views") Integer views);

	@Query("SELECT b FROM Blog b LEFT JOIN FETCH b.category LEFT JOIN FETCH b.tags WHERE b.id = :id")
	Blog getBlogById(@Param("id") Long id);

	@Query("SELECT b.title FROM Blog b WHERE b.id = :id")
	String getTitleByBlogId(@Param("id") Long id);

	default BlogDetail getBlogByIdAndIsPublished(Long id) {
		Blog b = getBlogById(id);
		return b == null || !Boolean.TRUE.equals(b.getPublished()) ? null : copy(b, new BlogDetail());
	}

	@Query("SELECT b.password FROM Blog b WHERE b.id = :blogId")
	String getBlogPassword(@Param("blogId") Long blogId);

	@Transactional
	default int updateBlog(ynu.blog.model.dto.Blog blog) {
		Blog entity = findById(blog.getId()).orElse(null);
		if (entity == null)
			return 0;
		org.springframework.beans.BeanUtils.copyProperties(blog, entity, "id", "tags", "views", "createTime");
		saveAndFlush(entity);
		return 1;
	}

	@Query("SELECT COUNT(b) FROM Blog b")
	int countBlog();

	@Query("SELECT COUNT(b) FROM Blog b WHERE b.published = true")
	int countBlogByIsPublished();

	@Query("SELECT COUNT(b) FROM Blog b WHERE b.category.id = :categoryId")
	int countBlogByCategoryId(@Param("categoryId") Long categoryId);

	@Query("SELECT COUNT(b) FROM Blog b JOIN b.tags t WHERE t.id = :tagId")
	int countBlogByTagId(@Param("tagId") Long tagId);

	@Query("SELECT b.commentEnabled FROM Blog b WHERE b.id = :blogId")
	Boolean getCommentEnabledByBlogId(@Param("blogId") Long blogId);

	@Query("SELECT b.published FROM Blog b WHERE b.id = :blogId")
	Boolean getPublishedByBlogId(@Param("blogId") Long blogId);

	default List<CategoryBlogCount> getCategoryBlogCountList() {
		return categoryCounts().stream().map(r -> {
			CategoryBlogCount v = new CategoryBlogCount();
			v.setId(((Number) r[0]).longValue());
			v.setValue(Math.toIntExact(((Number) r[1]).longValue()));
			return v;
		}).toList();
	}

	@Query("SELECT b.category.id,COUNT(b) FROM Blog b WHERE b.category IS NOT NULL GROUP BY b.category.id ORDER BY b.category.id DESC")
	List<Object[]> categoryCounts();

	/**
	 * 按标题和分类分页查询博客
	 */
	@EntityGraph(attributePaths = "category")
	@Query("""
			SELECT b FROM Blog b
			LEFT JOIN b.category c
			WHERE (:title IS NULL OR :title = ''
			       OR b.title LIKE CONCAT('%', :title, '%'))
			AND (:categoryId IS NULL OR c.id = :categoryId)
			""")
	Page<Blog> findAdminPage(
			@Param("title") String title,
			@Param("categoryId") Long categoryId,
			Pageable pageable);

	/**
	 * 分页查询已发布的博客
	 */
	@Query(value = "SELECT b FROM Blog b LEFT JOIN FETCH b.category WHERE b.published = true", countQuery = "SELECT COUNT(b) FROM Blog b WHERE b.published = true")
	Page<Blog> findPublishedPage(Pageable pageable);

	/**
	 * 根据分类名称分页查询已发布的博客
	 */
	@EntityGraph(attributePaths = "category")
	@Query("""
			SELECT b FROM Blog b
			WHERE b.published = true
			AND b.category.name = :categoryName
			""")
	Page<Blog> findPublishedPageByCategory(
			@Param("categoryName") String categoryName,
			Pageable pageable);

	/**
	 * 根据标签名称分页查询已发布的博客
	 */
	@EntityGraph(attributePaths = "category")
	@Query("""
			SELECT DISTINCT b FROM Blog b
			JOIN b.tags t
			WHERE b.published = true
			AND t.name = :tagName
			""")
	Page<Blog> findPublishedPageByTag(
			@Param("tagName") String tagName,
			Pageable pageable);

	static <T> T copy(Object source, T target) {
		org.springframework.beans.BeanUtils.copyProperties(source, target);
		return target;
	}

	@Query("SELECT b FROM Blog b LEFT JOIN FETCH b.category WHERE b.published = true ORDER BY b.createTime DESC")
	List<Blog> publishedEntities();

	@Query("SELECT b FROM Blog b WHERE b.published = true AND (b.password IS NULL OR b.password = '') AND (b.title LIKE CONCAT('%',:query,'%') OR b.content LIKE CONCAT('%',:query,'%')) ORDER BY b.createTime DESC")
	List<Blog> searchEntities(@Param("query") String query);

	@Query(value = "SELECT * FROM blog WHERE is_published = true AND DATE_FORMAT(create_time,'%Y-%m') = :yearMonth ORDER BY create_time DESC", nativeQuery = true)
	List<Blog> archiveEntities(@Param("yearMonth") String yearMonth);

	@Query(value = "SELECT * FROM blog WHERE is_published = true AND is_recommend = true ORDER BY RAND() LIMIT :limitNum", nativeQuery = true)
	List<Blog> randomEntities(@Param("limitNum") Integer limitNum);

}
