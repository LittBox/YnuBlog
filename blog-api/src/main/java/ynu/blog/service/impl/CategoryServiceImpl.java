package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import ynu.blog.constant.RedisKeyConstants;
import ynu.blog.dao.CategoryDao;
import ynu.blog.entity.Category;
import ynu.blog.exception.NotFoundException;
import ynu.blog.exception.PersistenceException;

import ynu.blog.service.CategoryService;
import ynu.blog.service.RedisService;
import ynu.blog.service.TagService;

import java.util.List;

/**
 * @Description: 博客分类业务层实现
 */
@Service
public class CategoryServiceImpl implements CategoryService {
	@Autowired
	CategoryDao categoryDao;

	@Autowired
	TagService tagService;
	@Autowired
	RedisService redisService;

	@Override
	public List<Category> getCategoryList() {
		return categoryDao.findAll(Sort.by(Sort.Direction.DESC, "id"));
	}

	@Override
	public Page<Category> getCategoryPage(Pageable pageable) {
		return categoryDao.findAll(pageable);
	}

	@Override
	public List<Category> getCategoryNameList() {
		String redisKey = RedisKeyConstants.CATEGORY_NAME_LIST;
		List<Category> categoryListFromRedis = redisService.getListByValue(redisKey, Category.class);
		if (categoryListFromRedis != null) {
			return categoryListFromRedis;
		}
		List<Category> categoryList = categoryDao.getCategoryNameList();
		redisService.saveListToValue(redisKey, categoryList);
		return categoryList;
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveCategory(Category category) {
		categoryDao.save(category);
		redisService.deleteCacheByKey(RedisKeyConstants.CATEGORY_NAME_LIST);
	}

	@Override
	public Category getCategoryById(Long id) {
		return categoryDao.findById(id)
				.orElseThrow(() -> new NotFoundException("分类不存在"));
	}

	@Override
	public Category getCategoryByName(String name) {
		return categoryDao.getCategoryByName(name);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteCategoryById(Long id) {
		if (!categoryDao.existsById(id)) {
			throw new PersistenceException("删除分类失败");
		}
		categoryDao.deleteById(id);
		redisService.deleteCacheByKey(RedisKeyConstants.CATEGORY_NAME_LIST);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateCategory(Category category) {
		if (category.getId() == null || !categoryDao.existsById(category.getId())) {
			throw new PersistenceException("分类更新失败");
		}
		categoryDao.save(category);
		redisService.deleteCacheByKey(RedisKeyConstants.CATEGORY_NAME_LIST);
		//修改了分类名，可能有首页文章关联了分类，也要更新首页缓存
		redisService.deleteCacheByKey(RedisKeyConstants.HOME_BLOG_INFO_LIST);
	}
}