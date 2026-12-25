package ynu.blog.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 博客浏览量
 */
@NoArgsConstructor
@Data
public class BlogView {
	private Long id;
	private Integer views;
}
