package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ynu.blog.entity.Comment;
import ynu.blog.model.vo.PageComment;

import java.util.List;

/**
 * @Description: 博客评论持久层接口
 */

public interface CommentDao extends JpaRepository<Comment, Long> {

	@Query("SELECT c FROM Comment c WHERE (:page IS NULL OR c.page = :page) AND (:page IS NULL OR :page <> 0 OR :blogId IS NULL OR c.blogId = :blogId) AND c.parentCommentId = :parentCommentId ORDER BY c.createTime DESC")
	List<Comment> getListByPageAndParentCommentId(@Param("page") Integer page, @Param("blogId") Long blogId, @Param("parentCommentId") Long parentCommentId);

	List<Comment> getListByParentCommentId(Long parentCommentId);

	default List<PageComment> getPageCommentListByPageAndParentCommentId(Integer page, Long blogId, Long parentCommentId) { return findReplies(page,blogId,parentCommentId,true).stream().map(c -> { PageComment v = new PageComment(); org.springframework.beans.BeanUtils.copyProperties(c,v); v.setParentCommentId(String.valueOf(c.getParentCommentId())); return v; }).toList(); }


	Comment getCommentById(Long id);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Comment c SET c.published = :published WHERE c.id = :commentId")
	int updateCommentPublishedById(@Param("commentId") Long commentId, @Param("published") Boolean published);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Comment c SET c.notice = :notice WHERE c.id = :commentId")
	int updateCommentNoticeById(@Param("commentId") Long commentId, @Param("notice") Boolean notice);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Comment c WHERE c.id = :commentId")
	int deleteCommentById(@Param("commentId") Long commentId);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Comment c WHERE c.blogId = :blogId")
	int deleteCommentsByBlogId(@Param("blogId") Long blogId);

	@Transactional
	default int updateComment(Comment comment) { Comment current = findById(comment.getId()).orElse(null); if (current == null) return 0; org.springframework.beans.BeanUtils.copyProperties(comment,current,"id","createTime","blogId","parentCommentId","page","ip","replyComments","blog"); saveAndFlush(current); return 1; }


	@Query("SELECT COUNT(c) FROM Comment c WHERE c.page = :page AND (:page <> 0 OR :blogId IS NULL OR c.blogId = :blogId) AND (:isPublished IS NULL OR c.published = :isPublished)")
	int countByPageAndIsPublished(@Param("page") Integer page, @Param("blogId") Long blogId, @Param("isPublished") Boolean isPublished);

	@Query("SELECT COUNT(c) FROM Comment c")
	int countComment();

	@Transactional
	default int saveComment(ynu.blog.model.dto.Comment comment) { Comment entity = new Comment(); org.springframework.beans.BeanUtils.copyProperties(comment,entity,"id"); saveAndFlush(entity); return 1; }


	// findPage(page, blogId, -1L, null, pageable);
	// 参数 当前传入值 业务含义
	// page page 评论所属页面类型
	// blogId blogId 博客文章 ID
	// parentCommentId -1L 查询父评论 ID 为 -1 的评论，通常为顶级评论
	// published null 不限制评论公开状态
	// pageable pageable 分页和排序条件
	@Query("""
			SELECT c FROM Comment c
			WHERE (:page IS NULL OR c.page = :page)
			AND (:page IS NULL OR :page <> 0 OR :blogId IS NULL OR c.blogId = :blogId)
			AND c.parentCommentId = :parentCommentId
			AND (:published IS NULL OR c.published = :published)
			""")
	Page<Comment> findPage(
			@Param("page") Integer page,
			@Param("blogId") Long blogId,
			@Param("parentCommentId") Long parentCommentId,
			@Param("published") Boolean published,
			Pageable pageable);


//		参数	业务含义
	// page	评论所属页面类型
	// blogId	博客文章 ID，仅在 page == 0 且 blogId 不为空时参与筛选
	// parentCommentId	父评论 ID
	// true	仅查询已公开的评论
	@Query("""
			SELECT c FROM Comment c
			WHERE c.page = :page
			AND (:page <> 0 OR :blogId IS NULL OR c.blogId = :blogId)
			AND c.parentCommentId = :parentCommentId
			AND c.published = :published
			ORDER BY c.createTime DESC
			""")
	List<Comment> findReplies(
			@Param("page") Integer page,
			@Param("blogId") Long blogId,
			@Param("parentCommentId") Long parentCommentId,
			@Param("published") Boolean published);
}
