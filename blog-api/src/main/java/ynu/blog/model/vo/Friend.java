package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 友链VO
 */
@NoArgsConstructor
@Data
public class Friend {
	private String nickname;//昵称
	private String description;//描述
	private String website;//站点
	private String avatar;//头像
}
