package ynu.blog.model.vo;


import lombok.Data;
import lombok.NoArgsConstructor;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * @Description: 分页结果
 */
@NoArgsConstructor
@Data
public class PageResult<T> {
	private Integer totalPage;//总页数
	private Long total;
	private List<T> list;//数据

	public PageResult(Integer totalPage, List<T> list) {
		this.totalPage = totalPage;
		this.list = list;
	}

	public PageResult(Page<T> page) {
		this.totalPage = page.getTotalPages();
		this.total = page.getTotalElements();
		this.list = page.getContent();
	}
}
