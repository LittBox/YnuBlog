package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.BlogDao;
import ynu.blog.dao.CommentDao;
import ynu.blog.entity.Comment;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.vo.PageComment;
import ynu.blog.model.vo.BlogIdAndTitle;

import ynu.blog.service.CommentService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * @Description: 博客评论业务层实现
 */
@Service
public class CommentServiceImpl implements CommentService {

	@Autowired
	CommentDao commentDao;

	@Autowired
	BlogDao blogDao;

	@Override
	public List<Comment> getListByPageAndParentCommentId(Integer page, Long blogId, Long parentCommentId) {
		List<Comment> comments = commentDao.getListByPageAndParentCommentId(page, blogId, parentCommentId);
		for (Comment c : comments) {
			//递归查询子评论及其子评论
			List<Comment> replyComments = getListByPageAndParentCommentId(page, blogId, c.getId());
			c.setReplyComments(replyComments);
		}
		return comments;
	}

	@Override
	public Page<Comment> getCommentPage(Integer page, Long blogId, Pageable pageable) {
		Page<Comment> commentPage = commentDao.findPage(page, blogId, -1L, null, pageable);
		List<Comment> comments = commentPage.getContent();
		for (Comment comment : comments) {
			populateBlog(comment);
			populateCommentReplies(comment, page, blogId, null);
		}
		return new PageImpl<>(comments, pageable, commentPage.getTotalElements());
	}

	@Override
	public List<PageComment> getPageCommentList(Integer page, Long blogId, Long parentCommentId) {
		List<PageComment> comments = getPageCommentListByPageAndParentCommentId(page, blogId, parentCommentId);
		for (PageComment c : comments) {
			List<PageComment> tmpComments = new ArrayList<>();
			getReplyComments(tmpComments, c.getReplyComments());
			//对于两列评论来说，按时间顺序排列应该比树形更合理些
			//排序一下
			Comparator<PageComment> comparator = Comparator.comparing(PageComment::getCreateTime);
			tmpComments.sort(comparator);

			c.setReplyComments(tmpComments);
		}
		return comments;
	}

	@Override
	public Page<PageComment> getPageCommentPage(Integer page, Long blogId, Pageable pageable) {
		Page<Comment> commentPage = commentDao.findPage(page, blogId, -1L, true, pageable);
		List<PageComment> comments = new ArrayList<>();
		for (Comment comment : commentPage.getContent()) {
			PageComment pageComment = toPageComment(comment);
			List<PageComment> replies = new ArrayList<>();
			collectPublicReplies(page, blogId, comment.getId(), comment.getNickname(), replies);
			replies.sort(Comparator.comparing(PageComment::getCreateTime));
			pageComment.setReplyComments(replies);
			comments.add(pageComment);
		}
		return new PageImpl<>(comments, pageable, commentPage.getTotalElements());
	}

	@Override
	public Comment getCommentById(Long id) {
		Comment comment = commentDao.getCommentById(id);
		if (comment == null) {
			throw new PersistenceException("评论不存在");
		}
		return comment;
	}

	/**
	 * 将所有子评论递归取出到一个List中
	 *
	 * @param comments
	 */
	private void getReplyComments(List<PageComment> tmpComments, List<PageComment> comments) {
		for (PageComment c : comments) {
			tmpComments.add(c);
			getReplyComments(tmpComments, c.getReplyComments());
		}
	}

	private List<PageComment> getPageCommentListByPageAndParentCommentId(Integer page, Long blogId, Long parentCommentId) {
		List<PageComment> comments = commentDao.getPageCommentListByPageAndParentCommentId(page, blogId, parentCommentId);
		for (PageComment c : comments) {
			List<PageComment> replyComments = getPageCommentListByPageAndParentCommentId(page, blogId, c.getId());
			c.setReplyComments(replyComments);
		}
		return comments;
	}

	private void populateCommentReplies(Comment comment, Integer page, Long blogId, Boolean published) {
		List<Comment> replies = commentDao.findReplies(page, blogId, comment.getId(), published);
		for (Comment reply : replies) {
			populateBlog(reply);
			populateCommentReplies(reply, page, blogId, published);
		}
		comment.setReplyComments(replies);
	}

	private void populateBlog(Comment comment) {
		if (comment.getBlogId() != null) {
			blogDao.findById(comment.getBlogId()).ifPresent(blog -> {
				BlogIdAndTitle blogInfo = new BlogIdAndTitle();
				blogInfo.setId(blog.getId());
				blogInfo.setTitle(blog.getTitle());
				comment.setBlog(blogInfo);
			});
		}
	}

	private void collectPublicReplies(Integer page, Long blogId, Long parentCommentId, String parentNickname, List<PageComment> replies) {
		for (Comment comment : commentDao.findReplies(page, blogId, parentCommentId, true)) {
			PageComment reply = toPageComment(comment);
			reply.setParentCommentNickname(parentNickname);
			replies.add(reply);
			collectPublicReplies(page, blogId, comment.getId(), comment.getNickname(), replies);
		}
	}

	private PageComment toPageComment(Comment comment) {
		PageComment pageComment = new PageComment();
		pageComment.setId(comment.getId());
		pageComment.setNickname(comment.getNickname());
		pageComment.setContent(comment.getContent());
		pageComment.setAvatar(comment.getAvatar());
		pageComment.setCreateTime(comment.getCreateTime());
		pageComment.setWebsite(comment.getWebsite());
		pageComment.setAdminComment(comment.getAdminComment());
		pageComment.setParentCommentId(String.valueOf(comment.getParentCommentId()));
		return pageComment;
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateCommentPublishedById(Long commentId, Boolean published) {
		//如果是隐藏评论，则所有子评论都要修改成隐藏状态
		if (!published) {
			List<Comment> comments = getAllReplyComments(commentId);
			for (Comment c : comments) {
				hideComment(c);
			}
		}

		if (commentDao.updateCommentPublishedById(commentId, published) != 1) {
			throw new PersistenceException("操作失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateCommentNoticeById(Long commentId, Boolean notice) {
		if (commentDao.updateCommentNoticeById(commentId, notice) != 1) {
			throw new PersistenceException("操作失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteCommentById(Long commentId) {
		List<Comment> comments = getAllReplyComments(commentId);
		for (Comment c : comments) {
			delete(c);
		}
		if (commentDao.deleteCommentById(commentId) != 1) {
			throw new PersistenceException("评论删除失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteCommentsByBlogId(Long blogId) {
		commentDao.deleteCommentsByBlogId(blogId);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateComment(Comment comment) {
		if (commentDao.updateComment(comment) != 1) {
			throw new PersistenceException("评论修改失败");
		}
	}

	@Override
	public int countByPageAndIsPublished(Integer page, Long blogId, Boolean isPublished) {
		return commentDao.countByPageAndIsPublished(page, blogId, isPublished);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveComment(ynu.blog.model.dto.Comment comment) {
		if (commentDao.saveComment(comment) != 1) {
			throw new PersistenceException("评论失败");
		}
	}

	/**
	 * 递归删除子评论
	 *
	 * @param comment 需要删除子评论的父评论
	 */
	private void delete(Comment comment) {
		for (Comment c : comment.getReplyComments()) {
			delete(c);
		}
		if (commentDao.deleteCommentById(comment.getId()) != 1) {
			throw new PersistenceException("评论删除失败");
		}
	}

	/**
	 * 递归隐藏子评论
	 *
	 * @param comment 需要隐藏子评论的父评论
	 */
	private void hideComment(Comment comment) {
		for (Comment c : comment.getReplyComments()) {
			hideComment(c);
		}
		if (commentDao.updateCommentPublishedById(comment.getId(), false) != 1) {
			throw new PersistenceException("操作失败");
		}
	}

	/**
	 * 按id递归查询子评论
	 *
	 * @param parentCommentId 需要查询子评论的父评论id
	 * @return
	 */
	private List<Comment> getAllReplyComments(Long parentCommentId) {
		List<Comment> comments = commentDao.getListByParentCommentId(parentCommentId);
		for (Comment c : comments) {
			List<Comment> replyComments = getAllReplyComments(c.getId());
			c.setReplyComments(replyComments);
		}
		return comments;
	}
}
