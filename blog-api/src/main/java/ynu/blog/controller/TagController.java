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
 * @Description: 标签
 */
@RestController
public class TagController {
	@Autowired
	BlogService blogService;

	/**
	 * 根据标签name分页查询公开博客列表
	 *
	 * @param tagName 标签name
	 * @param pageNum 页码
	 * @return
	 */
	@VisitLogger(VisitBehavior.TAG)
	@GetMapping("/tag")
	public Result tag(@RequestParam String tagName,
	                  @RequestParam(defaultValue = "1") Integer pageNum) {
		PageResult<BlogInfo> pageResult = blogService.getBlogInfoListByTagNameAndIsPublished(tagName,
				PageableUtils.fromPageNumber(pageNum, 5, Sort.by(Sort.Order.desc("top"), Sort.Order.desc("createTime"))));
		return Result.ok("请求成功", pageResult);
	}
}
