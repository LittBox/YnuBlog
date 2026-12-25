package ynu.blog.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 受保护文章密码DTO
 */
@NoArgsConstructor
@Data
public class BlogPassword {
	private Long blogId;
	private String password;
}
