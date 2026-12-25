package ynu.blog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ynu.blog.annotation.VisitLogger;
import ynu.blog.enums.VisitBehavior;
import ynu.blog.model.vo.BlogInfo;
import ynu.blog.model.vo.PageResult;
import ynu.blog.model.vo.Result;
import ynu.blog.service.BlogService;
import ynu.blog.util.PageableUtils;

/**
 * @Description: 分类
 */
@RestController
public class CategoryController {
	@Autowired
	BlogService blogService;

	/**
	 * 根据分类name分页查询公开博客列表
	 *
	 * @param categoryName 分类name
	 * @param pageNum      页码
	 * @return
	 */
	@VisitLogger(VisitBehavior.CATEGORY)
	@GetMapping("/category")
	public Result category(@RequestParam String categoryName,
	                       @RequestParam(defaultValue = "1") Integer pageNum) {
		PageResult<BlogInfo> pageResult = blogService.getBlogInfoListByCategoryNameAndIsPublished(categoryName,
				PageableUtils.fromPageNumber(pageNum, 5, Sort.by(Sort.Order.desc("top"), Sort.Order.desc("createTime"))));
		return Result.ok("请求成功", pageResult);
	}
}
