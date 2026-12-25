package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ynu.blog.entity.Comment;
import ynu.blog.model.vo.PageComment;

import java.util.List;

public interface CommentService {
	List<Comment> getListByPageAndParentCommentId(Integer page, Long blogId, Long parentCommentId);

	Page<Comment> getCommentPage(Integer page, Long blogId, Pageable pageable);

	List<PageComment> getPageCommentList(Integer page, Long blogId, Long parentCommentId);

	Page<PageComment> getPageCommentPage(Integer page, Long blogId, Pageable pageable);

	Comment getCommentById(Long id);

	void updateCommentPublishedById(Long commentId, Boolean published);

	void updateCommentNoticeById(Long commentId, Boolean notice);

	void deleteCommentById(Long commentId);

	void deleteCommentsByBlogId(Long blogId);

	void updateComment(Comment comment);

	int countByPageAndIsPublished(Integer page, Long blogId, Boolean isPublished);

	void saveComment(ynu.blog.model.dto.Comment comment);
}
