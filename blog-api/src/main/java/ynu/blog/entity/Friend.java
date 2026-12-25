package ynu.blog.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

/**
 * @Description: 友链
 */
@NoArgsConstructor
@Data
@Table(name = "friend")
@Entity
public class Friend {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nickname;//昵称
	private String description;//描述
	private String website;//站点
	private String avatar;//头像
	@jakarta.persistence.Column(name = "is_published")
	private Boolean published;//公开或隐藏
	private Integer views;//浏览次数
	private Date createTime;//创建时间
}
