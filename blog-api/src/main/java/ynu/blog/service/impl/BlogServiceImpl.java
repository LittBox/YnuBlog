package ynu.blog.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.blog.constant.RedisKeyConstants;
import ynu.blog.dao.BlogDao;
import ynu.blog.entity.Blog;
import ynu.blog.exception.NotFoundException;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.BlogView;
import ynu.blog.model.dto.BlogVisibility;
import ynu.blog.model.vo.ArchiveBlog;
import ynu.blog.model.vo.BlogDetail;
import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.NewBlog;
import ynu.blog.model.vo.PageResult;
import ynu.blog.model.vo.RandomBlog;
import ynu.blog.model.vo.SearchBlog;

import ynu.blog.service.BlogService;
import ynu.blog.service.RedisService;
import ynu.blog.service.TagService;
import ynu.blog.util.markdown.MarkdownUtils;
import jakarta.annotation.PostConstruct;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 博客文章业务层实现
 */
@Service
public class BlogServiceImpl implements BlogService {
	private static final Logger logger = LoggerFactory.getLogger(BlogServiceImpl.class);

	@Autowired
	BlogDao blogDao;

	@Autowired
	TagService tagService;

	@Autowired
	RedisService redisService;
	//随机博客显示5条
	private static final int randomBlogLimitNum = 5;
	//最新推荐博客显示3条
	private static final int newBlogPageSize = 3;
	//每页显示5条博客简介
	private static final int pageSize = 5;
	//博客简介列表排序方式
	private static final String orderBy = "is_top desc, create_time desc";
	//私密博客提示
	private static final String PRIVATE_BLOG_DESCRIPTION = "此文章受密码保护！";

	/**
	 * 项目启动时，保存所有博客的浏览量到Redis
	 */
	@PostConstruct
	private void saveBlogViewsToRedis() {
		String redisKey = RedisKeyConstants.BLOG_VIEWS_MAP;
		Map<Long, Integer> blogViewsMap = getBlogViewsMap();
		blogViewsMap.forEach((blogId, views) ->
				redisService.saveKVToHashIfAbsent(redisKey, blogId, views));
	}

	@Override
	public List<Blog> getListByTitleAndCategoryId(String title, Integer categoryId) {
		return blogDao.getListByTitleAndCategoryId(title, categoryId);
	}

	@Override
	public Page<Blog> getBlogPage(String title, Integer categoryId, Pageable pageable) {
		Page<Blog> page = blogDao.findAdminPage(title, categoryId == null ? null : categoryId.longValue(), pageable);
		page.getContent().forEach(blog -> blog.setTags(List.of()));
		return page;
	}

	@Override
	public List<SearchBlog> getSearchBlogListByQueryAndIsPublished(String query) {
		List<SearchBlog> searchBlogs = blogDao.getSearchBlogListByQueryAndIsPublished(query);
		// 数据库的处理是不区分大小写的，那么这里的匹配串处理也应该不区分大小写，否则会出现不准确的结果
		query = query.toUpperCase();
		for (SearchBlog searchBlog : searchBlogs) {
			String content = searchBlog.getContent().toUpperCase();
			int contentLength = content.length();
			int index = content.indexOf(query) - 10;
			index = Math.max(index, 0);
			int end = index + 21;//以关键字字符串为中心返回21个字
			end = Math.min(end, contentLength - 1);
			searchBlog.setContent(searchBlog.getContent().substring(index, end));
		}
		return searchBlogs;
	}

	@Override
	public List<Blog> getIdAndTitleList() {
		return blogDao.getIdAndTitleList();
	}

	@Override
	public List<NewBlog> getNewBlogListByIsPublished() {
		String redisKey = RedisKeyConstants.NEW_BLOG_LIST;
		List<NewBlog> newBlogListFromRedis = redisService.getListByValue(redisKey,NewBlog.class);
		if (newBlogListFromRedis != null) {
			return newBlogListFromRedis;
		}
		Page<Blog> blogPage = blogDao.findPublishedPage(PageRequest.of(0, newBlogPageSize, Sort.by(Sort.Direction.DESC, "createTime")));
		List<NewBlog> newBlogList = blogPage.getContent().stream().map(blog -> {
			NewBlog newBlog = new NewBlog();
			newBlog.setId(blog.getId());
			newBlog.setTitle(blog.getTitle());
			newBlog.setPassword(blog.getPassword());
			return newBlog;
		}).toList();
		for (NewBlog newBlog : newBlogList) {
			if (!"".equals(newBlog.getPassword())) {
				newBlog.setPrivacy(true);
				newBlog.setPassword("");
			} else {
				newBlog.setPrivacy(false);
			}
		}
		redisService.saveListToValue(redisKey, newBlogList);
		return newBlogList;
	}

	@Override
	public PageResult<BlogInfo> getBlogInfoListByIsPublished(Pageable pageable) {
		int pageNum = pageable.getPageNumber() + 1;
		String redisKey = RedisKeyConstants.HOME_BLOG_INFO_LIST;
		//redis已有当前页缓存
		PageResult<BlogInfo> pageResultFromRedis = redisService.getBlogInfoPageResultByHash(redisKey, pageNum);
		if (pageResultFromRedis != null) {
			setBlogViewsFromRedisToPageResult(pageResultFromRedis);
			return pageResultFromRedis;
		}
		//redis没有缓存，从数据库查询，并添加缓存
		Page<Blog> blogPage = blogDao.findPublishedPage(pageable);
		List<BlogInfo> blogInfos = processBlogInfosPassword(blogPage.map(this::toBlogInfo).getContent());
		PageResult<BlogInfo> pageResult = new PageResult<>(new PageImpl<>(blogInfos, pageable, blogPage.getTotalElements()));
		setBlogViewsFromRedisToPageResult(pageResult);
		//添加首页缓存
		redisService.saveKVToHash(redisKey, pageNum, pageResult);
		return pageResult;
	}

	/**
	 * 将pageResult中博客对象的浏览量设置为Redis中的最新值
	 *
	 * @param pageResult
	 */
	private void setBlogViewsFromRedisToPageResult(PageResult<BlogInfo> pageResult) {
		String redisKey = RedisKeyConstants.BLOG_VIEWS_MAP;
		List<BlogInfo> blogInfos = pageResult.getList();
		for (BlogInfo blogInfo : blogInfos) {
			Long blogId = blogInfo.getId();
			Object cachedViews = redisService.getValueByHashKey(redisKey, blogId);
			if (cachedViews == null) {
				Integer databaseViews = blogInfo.getViews();
				if (databaseViews == null) {
					logger.warn("Blog {} has no stored view count; initializing it to zero", blogId);
					databaseViews = 0;
				}
				logger.warn("Redis view count for blog {} is missing; restoring it from the database", blogId);
				redisService.saveKVToHashIfAbsent(redisKey, blogId, databaseViews);
				cachedViews = redisService.getValueByHashKey(redisKey, blogId);
			}
			if (!(cachedViews instanceof Number views)) {
				throw new IllegalStateException("Invalid Redis view count for blog " + blogId);
			}
			blogInfo.setViews(views.intValue());
		}
	}

	@Override
	public PageResult<BlogInfo> getBlogInfoListByCategoryNameAndIsPublished(String categoryName, Pageable pageable) {
		Page<Blog> blogPage = blogDao.findPublishedPageByCategory(categoryName, pageable);
		List<BlogInfo> blogInfos = processBlogInfosPassword(blogPage.map(this::toBlogInfo).getContent());
		PageResult<BlogInfo> pageResult = new PageResult<>(new PageImpl<>(blogInfos, pageable, blogPage.getTotalElements()));
		setBlogViewsFromRedisToPageResult(pageResult);
		return pageResult;
	}

	@Override
	public PageResult<BlogInfo> getBlogInfoListByTagNameAndIsPublished(String tagName, Pageable pageable) {
		Page<Blog> blogPage = blogDao.findPublishedPageByTag(tagName, pageable);
		List<BlogInfo> blogInfos = processBlogInfosPassword(blogPage.map(this::toBlogInfo).getContent());
		PageResult<BlogInfo> pageResult = new PageResult<>(new PageImpl<>(blogInfos, pageable, blogPage.getTotalElements()));
		setBlogViewsFromRedisToPageResult(pageResult);
		return pageResult;
	}

	private List<BlogInfo> processBlogInfosPassword(List<BlogInfo> blogInfos) {
		for (BlogInfo blogInfo : blogInfos) {
			if (!"".equals(blogInfo.getPassword())) {
				blogInfo.setPrivacy(true);
				blogInfo.setPassword("");
				blogInfo.setDescription(PRIVATE_BLOG_DESCRIPTION);
			} else {
				blogInfo.setPrivacy(false);
				blogInfo.setDescription(MarkdownUtils.markdownToHtmlExtensions(blogInfo.getDescription()));
			}
			blogInfo.setTags(tagService.getTagListByBlogId(blogInfo.getId()));
		}
		return blogInfos;
	}

	private BlogInfo toBlogInfo(Blog blog) {
		BlogInfo blogInfo = new BlogInfo();
		blogInfo.setId(blog.getId());
		blogInfo.setTitle(blog.getTitle());
		blogInfo.setDescription(blog.getDescription());
		blogInfo.setCreateTime(blog.getCreateTime());
		blogInfo.setViews(blog.getViews());
		blogInfo.setWords(blog.getWords());
		blogInfo.setReadTime(blog.getReadTime());
		blogInfo.setTop(blog.getTop());
		blogInfo.setPassword(blog.getPassword());
		blogInfo.setCategory(blog.getCategory());
		return blogInfo;
	}

	@Override
	public Map<String, Object> getArchiveBlogAndCountByIsPublished() {
		String redisKey = RedisKeyConstants.ARCHIVE_BLOG_MAP;
		Map<String, Object> mapFromRedis = redisService.getMapByValue(redisKey, Object.class);
		if (mapFromRedis != null) {
			return mapFromRedis;
		}
		List<String> groupYearMonth = blogDao.getGroupYearMonthByIsPublished();
		Map<String, List<ArchiveBlog>> archiveBlogMap = new LinkedHashMap<>();
		for (String s : groupYearMonth) {
			List<ArchiveBlog> archiveBlogs = blogDao.getArchiveBlogListByYearMonthAndIsPublished(s);
			for (ArchiveBlog archiveBlog : archiveBlogs) {
				if (!"".equals(archiveBlog.getPassword())) {
					archiveBlog.setPrivacy(true);
					archiveBlog.setPassword("");
				} else {
					archiveBlog.setPrivacy(false);
				}
			}
			archiveBlogMap.put(s, archiveBlogs);
		}
		Integer count = countBlogByIsPublished();
		Map<String, Object> map = new HashMap<>(4);
		map.put("blogMap", archiveBlogMap);
		map.put("count", count);
		redisService.saveMapToValue(redisKey, map);
		return map;
	}

	@Override
	public List<RandomBlog> getRandomBlogListByLimitNumAndIsPublishedAndIsRecommend() {
		List<RandomBlog> randomBlogs = blogDao.getRandomBlogListByLimitNumAndIsPublishedAndIsRecommend(randomBlogLimitNum);
		for (RandomBlog randomBlog : randomBlogs) {
			if (!"".equals(randomBlog.getPassword())) {
				randomBlog.setPrivacy(true);
				randomBlog.setPassword("");
			} else {
				randomBlog.setPrivacy(false);
			}
		}
		return randomBlogs;
	}

	private Map<Long, Integer> getBlogViewsMap() {
		List<BlogView> blogViewList = blogDao.getBlogViewsList();
		Map<Long, Integer> blogViewsMap = new HashMap<>(128);
		for (BlogView blogView : blogViewList) {
			Integer views = blogView.getViews();
			if (views == null) {
				logger.warn("Blog {} has no stored view count; initializing it to zero", blogView.getId());
				views = 0;
			}
			blogViewsMap.put(blogView.getId(), views);
		}
		return blogViewsMap;
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteBlogById(Long id) {
		if (blogDao.deleteBlogById(id) != 1) {
			throw new NotFoundException("该博客不存在");
		}
		deleteBlogRedisCache();
		redisService.deleteByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, id);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteBlogTagByBlogId(Long blogId) {
		if (blogDao.deleteBlogTagByBlogId(blogId) == 0) {
			throw new PersistenceException("维护博客标签关联表失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveBlog(ynu.blog.model.dto.Blog blog) {
		if (blogDao.saveBlog(blog) != 1) {
			throw new PersistenceException("添加博客失败");
		}
		redisService.saveKVToHash(RedisKeyConstants.BLOG_VIEWS_MAP, blog.getId(), 0);
		deleteBlogRedisCache();
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveBlogTag(Long blogId, Long tagId) {
		if (blogDao.saveBlogTag(blogId, tagId) != 1) {
			throw new PersistenceException("维护博客标签关联表失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateBlogRecommendById(Long blogId, Boolean recommend) {
		if (blogDao.updateBlogRecommendById(blogId, recommend) != 1) {
			throw new PersistenceException("操作失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateBlogVisibilityById(Long blogId, BlogVisibility blogVisibility) {
		if (blogDao.updateBlogVisibilityById(blogId, blogVisibility) != 1) {
			throw new PersistenceException("操作失败");
		}
		redisService.deleteCacheByKey(RedisKeyConstants.HOME_BLOG_INFO_LIST);
		redisService.deleteCacheByKey(RedisKeyConstants.NEW_BLOG_LIST);
		redisService.deleteCacheByKey(RedisKeyConstants.ARCHIVE_BLOG_MAP);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateBlogTopById(Long blogId, Boolean top) {
		if (blogDao.updateBlogTopById(blogId, top) != 1) {
			throw new PersistenceException("操作失败");
		}
		redisService.deleteCacheByKey(RedisKeyConstants.HOME_BLOG_INFO_LIST);
	}

	@Override
	public void updateViewsToRedis(Long blogId) {
		redisService.incrementByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, blogId, 1);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateViews(Long blogId, Integer views) {
		if (blogDao.updateViews(blogId, views) != 1) {
			throw new PersistenceException("更新失败");
		}
	}

	@Override
	public Blog getBlogById(Long id) {
		Blog blog = blogDao.getBlogById(id);
		if (blog == null) {
			throw new NotFoundException("博客不存在");
		}
		/**
		 * 将浏览量设置为Redis中的最新值
		 * 这里如果出现异常，查看第 152 行注释说明
		 * @see BlogServiceImpl#setBlogViewsFromRedisToPageResult
		 */
		int view = (int) redisService.getValueByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, blog.getId());
		blog.setViews(view);
		return blog;
	}

	@Override
	public String getTitleByBlogId(Long id) {
		return blogDao.getTitleByBlogId(id);
	}

	@Override
	public BlogDetail getBlogByIdAndIsPublished(Long id) {
		BlogDetail blog = blogDao.getBlogByIdAndIsPublished(id);
		if (blog == null) {
			throw new NotFoundException("该博客不存在");
		}
		blog.setContent(MarkdownUtils.markdownToHtmlExtensions(blog.getContent()));
		/**
		 * 将浏览量设置为Redis中的最新值
		 * 这里如果出现异常，查看第 152 行注释说明
		 * @see BlogServiceImpl#setBlogViewsFromRedisToPageResult
		 */
		int view = (int) redisService.getValueByHashKey(RedisKeyConstants.BLOG_VIEWS_MAP, blog.getId());
		blog.setViews(view);
		return blog;
	}

	@Override
	public String getBlogPassword(Long blogId) {
		return blogDao.getBlogPassword(blogId);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateBlog(ynu.blog.model.dto.Blog blog) {
		if (blogDao.updateBlog(blog) != 1) {
			throw new PersistenceException("更新博客失败");
		}
		deleteBlogRedisCache();
		redisService.saveKVToHash(RedisKeyConstants.BLOG_VIEWS_MAP, blog.getId(), blog.getViews());
	}

	@Override
	public int countBlogByIsPublished() {
		return blogDao.countBlogByIsPublished();
	}

	@Override
	public int countBlogByCategoryId(Long categoryId) {
		return blogDao.countBlogByCategoryId(categoryId);
	}

	@Override
	public int countBlogByTagId(Long tagId) {
		return blogDao.countBlogByTagId(tagId);
	}

	@Override
	public Boolean getCommentEnabledByBlogId(Long blogId) {
		return blogDao.getCommentEnabledByBlogId(blogId);
	}

	@Override
	public Boolean getPublishedByBlogId(Long blogId) {
		return blogDao.getPublishedByBlogId(blogId);
	}

	/**
	 * 删除首页缓存、最新推荐缓存、归档页面缓存、博客浏览量缓存
	 */
	private void deleteBlogRedisCache() {
		redisService.deleteCacheByKey(RedisKeyConstants.HOME_BLOG_INFO_LIST);
		redisService.deleteCacheByKey(RedisKeyConstants.NEW_BLOG_LIST);
		redisService.deleteCacheByKey(RedisKeyConstants.ARCHIVE_BLOG_MAP);
	}
}
