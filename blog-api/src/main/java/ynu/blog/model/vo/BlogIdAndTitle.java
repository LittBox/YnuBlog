package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 评论管理页面按博客title查询评论
 */
@NoArgsConstructor
@Data
public class BlogIdAndTitle {
	private Long id;
	private String title;
}
