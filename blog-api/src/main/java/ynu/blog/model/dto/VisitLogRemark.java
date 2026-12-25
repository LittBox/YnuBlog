package ynu.blog.model.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


/**
 * 访问日志备注
 *
 * @date: 2022-01-08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class VisitLogRemark {
	/**
	 * 访问内容
	 */
	private String content;

	/**
	 * 备注
	 */
	private String remark;
}
