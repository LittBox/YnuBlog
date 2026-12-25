package ynu.blog.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.NoArgsConstructor;

import ynu.blog.model.vo.BlogIdAndTitle;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: 博客评论
 */
@NoArgsConstructor
@Data
@Table(name = "comment")
@Entity
public class Comment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nickname;//昵称
	private String email;//邮箱
	private String content;//评论内容
	private String avatar;//头像(图片路径)
	private Date createTime;//评论时间
	private String website;//个人网站
	private String ip;//评论者ip地址
	@jakarta.persistence.Column(name = "is_published")
	private Boolean published;//公开或回收站
	@jakarta.persistence.Column(name = "is_admin_comment")
	private Boolean adminComment;//博主回复
	private Integer page;//0普通文章，1关于我页面
	@jakarta.persistence.Column(name = "is_notice")
	private Boolean notice;//接收邮件提醒
	private Long parentCommentId;//父评论id
	private String qq;//如果评论昵称为QQ号，则将昵称和头像置为QQ昵称和QQ头像，并将此字段置为QQ号备份

	@jakarta.persistence.Column(name = "blog_id")
	private Long blogId;
	@Transient
	private BlogIdAndTitle blog;//所属的文章
	@Transient
	private List<Comment> replyComments = new ArrayList<>();//回复该评论的评论
}
