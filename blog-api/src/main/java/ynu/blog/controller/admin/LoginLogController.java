package ynu.blog.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ynu.blog.model.vo.PageResult;
import ynu.blog.model.vo.Result;
import ynu.blog.service.LoginLogService;
import ynu.blog.util.PageableUtils;

/**
 * @Description: 登录日志后台管理
 */
@RestController
@RequestMapping("/admin")
public class LoginLogController {
	@Autowired
	LoginLogService loginLogService;

	/**
	 * 分页查询登录日志列表
	 *
	 * @param date     按操作时间查询
	 * @param pageNum  页码
	 * @param pageSize 每页个数
	 * @return
	 */
	@GetMapping("/loginLogs")
	public Result loginLogs(@RequestParam(defaultValue = "") String[] date,
	                        @RequestParam(defaultValue = "1") Integer pageNum,
	                        @RequestParam(defaultValue = "10") Integer pageSize) {
		String startDate = null;
		String endDate = null;
		if (date.length == 2) {
			startDate = date[0];
			endDate = date[1];
		}
		return Result.ok("请求成功", new PageResult<>(loginLogService.getLoginLogPageByDate(startDate, endDate,
				PageableUtils.fromPageNumber(pageNum, pageSize, Sort.by(Sort.Direction.DESC, "createTime")))));
	}

	/**
	 * 按id删除登录日志
	 *
	 * @param id 日志id
	 * @return
	 */
	@DeleteMapping("/loginLog")
	public Result delete(@RequestParam Long id) {
		loginLogService.deleteLoginLogById(id);
		return Result.ok("删除成功");
	}
}
