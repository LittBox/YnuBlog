package ynu.blog.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * @Description: 博客文章
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "blog")
@Entity
public class Blog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;//文章标题
	private String firstPicture;//文章首图，用于随机文章展示
	private String content;//文章正文
	private String description;//描述
	@jakarta.persistence.Column(name = "is_published")
	private Boolean published;//公开或私密
	@jakarta.persistence.Column(name = "is_recommend")
	private Boolean recommend;//推荐开关
	@jakarta.persistence.Column(name = "is_appreciation")
	private Boolean appreciation;//赞赏开关
	@jakarta.persistence.Column(name = "is_comment_enabled")
	private Boolean commentEnabled;//评论开关
	@jakarta.persistence.Column(name = "is_top")
	private Boolean top;//是否置顶
	private Date createTime;//创建时间
	private Date updateTime;//更新时间
	private Integer views;//浏览次数
	private Integer words;//文章字数
	private Integer readTime;//阅读时长(分钟)
	private String password;//密码保护

	@Transient
	private User user;//文章作者(因为是个人博客，也可以不加作者字段，暂且加上)
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id")
	private Category category;//文章分类
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "blog_tag", joinColumns = @JoinColumn(name = "blog_id"), inverseJoinColumns = @JoinColumn(name = "tag_id"))
	private List<Tag> tags = new ArrayList<>();//文章标签
}
