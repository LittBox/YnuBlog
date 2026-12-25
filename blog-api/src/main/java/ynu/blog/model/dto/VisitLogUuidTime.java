package ynu.blog.model.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


import java.util.Date;

/**
 * @Description: 访客更新DTO
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class VisitLogUuidTime {
	private String uuid;
	private Date time;
	private Integer pv;
}
