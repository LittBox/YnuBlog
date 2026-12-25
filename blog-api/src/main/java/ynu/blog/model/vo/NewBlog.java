package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 最新推荐博客
 */
@NoArgsConstructor
@Data
public class NewBlog {
	private Long id;
	private String title;
	private String password;
	private Boolean privacy;
}
