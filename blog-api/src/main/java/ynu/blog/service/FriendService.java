package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ynu.blog.entity.Friend;
import ynu.blog.model.vo.FriendInfo;

import java.util.List;

public interface FriendService {
	List<Friend> getFriendList();

	Page<Friend> getFriendPage(Pageable pageable);

	List<ynu.blog.model.vo.Friend> getFriendVOList();

	void updateFriendPublishedById(Long friendId, Boolean published);

	void saveFriend(Friend friend);

	void updateFriend(ynu.blog.model.dto.Friend friend);

	void deleteFriend(Long id);

	void updateViewsByNickname(String nickname);

	FriendInfo getFriendInfo(boolean cache, boolean md);

	void updateFriendInfoContent(String content);

	void updateFriendInfoCommentEnabled(Boolean commentEnabled);
}
