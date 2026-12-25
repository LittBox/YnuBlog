package ynu.blog.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * @Description: 博客分类
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "category")
@Entity
public class Category {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@jakarta.persistence.Column(name = "category_name")
	private String name;//分类名称
	@Transient
	private List<Blog> blogs = new ArrayList<>();//该分类下的博客文章
}
