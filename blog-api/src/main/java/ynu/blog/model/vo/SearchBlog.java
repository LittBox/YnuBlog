package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 关键字搜索博客
 */
@NoArgsConstructor
@Data
public class SearchBlog {
	private Long id;
	private String title;
	private String content;
}
