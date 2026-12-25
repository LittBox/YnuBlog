package ynu.blog.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ynu.blog.constant.RedisKeyConstants;
import ynu.blog.dao.BlogDao;
import ynu.blog.entity.Blog;
import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.PageResult;
import ynu.blog.service.RedisService;
import ynu.blog.service.TagService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BlogServiceImplTest {
	private final BlogDao blogDao = mock(BlogDao.class);
	private final TagService tagService = mock(TagService.class);
	private final RedisService redisService = mock(RedisService.class);
	private final BlogServiceImpl blogService = new BlogServiceImpl();

	@BeforeEach
	void setUp() {
		blogService.blogDao = blogDao;
		blogService.tagService = tagService;
		blogService.redisService = redisService;
	}

	@Test
	void restoresMissingRedisViewCountFromDatabase() {
		long blogId = 42L;
		Pageable pageable = PageRequest.of(0, 5);
		Blog blog = createBlog(blogId, 9);
		when(blogDao.findPublishedPageByCategory(eq("生活"), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(blog), pageable, 1));
		when(tagService.getTagListByBlogId(blogId)).thenReturn(List.of());
		when(redisService.getValueByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, blogId))
				.thenReturn(null, 9);

		PageResult<BlogInfo> result = blogService.getBlogInfoListByCategoryNameAndIsPublished("生活", pageable);

		assertEquals(9, result.getList().getFirst().getViews());
		verify(redisService).saveKVToHashIfAbsent(RedisKeyConstants.BLOG_VIEWS_MAP, blogId, 9);
	}

	@Test
	void keepsExistingRedisViewCount() {
		long blogId = 42L;
		Pageable pageable = PageRequest.of(0, 5);
		Blog blog = createBlog(blogId, 9);
		when(blogDao.findPublishedPageByCategory(eq("生活"), any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(blog), pageable, 1));
		when(tagService.getTagListByBlogId(blogId)).thenReturn(List.of());
		when(redisService.getValueByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, blogId)).thenReturn(12);

		PageResult<BlogInfo> result = blogService.getBlogInfoListByCategoryNameAndIsPublished("生活", pageable);

		assertEquals(12, result.getList().getFirst().getViews());
		verify(redisService, never()).saveKVToHashIfAbsent(
				RedisKeyConstants.BLOG_VIEWS_MAP, blogId, 9);
	}

	private Blog createBlog(long id, int views) {
		Blog blog = new Blog();
		blog.setId(id);
		blog.setViews(views);
		blog.setDescription("");
		blog.setPassword("");
		return blog;
	}
}
