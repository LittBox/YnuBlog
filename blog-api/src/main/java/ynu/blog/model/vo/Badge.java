package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: GitHub徽标
 */
@NoArgsConstructor
@Data
public class Badge {
	private String title;
	private String url;
	private String subject;
	private String value;
	private String color;
}
