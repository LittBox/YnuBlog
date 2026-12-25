package ynu.blog.model.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


/**
 * @Description: UserAgent解析DTO
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserAgentDTO {
	private String os;
	private String browser;
}
