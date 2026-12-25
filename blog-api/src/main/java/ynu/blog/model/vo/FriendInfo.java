package ynu.blog.model.vo;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 友链页面信息
 */
@NoArgsConstructor
@Data
public class FriendInfo {
	private String content;
	private Boolean commentEnabled;
}
