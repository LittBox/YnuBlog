package ynu.blog.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @Description: 登录账号密码
 */
@NoArgsConstructor
@Data
public class LoginInfo {
	private String username;
	private String password;
}
