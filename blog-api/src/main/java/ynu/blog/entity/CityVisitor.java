package ynu.blog.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;


/**
 * @Description: 城市访客数量
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "city_visitor")
@Entity
public class CityVisitor {
	@Id
	private String city;//城市名称
	private Integer uv;//独立访客数量
}
