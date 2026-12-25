package ynu.blog.entity;

import lombok.Data;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;


/**
 * @Description: 访问记录
 */
@NoArgsConstructor
@Data
@Table(name = "visit_record")
@Entity
public class VisitRecord {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Integer pv;//访问量，（Page View），页面浏览量
	private Integer uv;//独立用户，（Unique Visitor），独立访客数
	private String date;//日期"12-25"

	public VisitRecord(Integer pv, Integer uv, String date) {
		this.pv = pv;
		this.uv = uv;
		this.date = date;
	}
}
