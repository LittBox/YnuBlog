package ynu.blog.util.comment.channel;

import ynu.blog.model.dto.Comment;

/**
 * 评论提醒方式
 *
 * @date: 2026-12-25
 */
public interface CommentNotifyChannel {
	/**
	 * 通过指定方式通知自己
	 *
	 * @param comment 当前收到的评论
	 */
	void notifyMyself(Comment comment);
}
