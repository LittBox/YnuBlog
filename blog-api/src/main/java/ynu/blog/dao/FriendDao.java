package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.Friend;

import java.util.List;

/**
 * @Description: 友链持久层接口
 */

public interface FriendDao extends JpaRepository<Friend, Long>{

	@Query("SELECT f FROM Friend f ORDER BY f.id DESC")
	List<Friend> getFriendList();

	default List<ynu.blog.model.vo.Friend> getFriendVOList() { return getFriendList().stream().filter(f -> Boolean.TRUE.equals(f.getPublished())).map(f -> copy(f,new ynu.blog.model.vo.Friend())).toList(); }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Friend f SET f.published = :published WHERE f.id = :id")
	int updateFriendPublishedById(@Param("id") Long id, @Param("published") Boolean published);

	@Transactional
	default int saveFriend(Friend friend) { saveAndFlush(friend); return 1; }

	@Transactional
	default int updateFriend(ynu.blog.model.dto.Friend friend) { Friend current = findById(friend.getId()).orElse(null); if (current == null) return 0; org.springframework.beans.BeanUtils.copyProperties(friend,current,"id","views","createTime"); saveAndFlush(current); return 1; }


	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Friend f WHERE f.id = :id")
	int deleteFriend(@Param("id") Long id);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Friend f SET f.views = COALESCE(f.views,0)+1 WHERE f.nickname = :nickname")
	int updateViewsByNickname(@Param("nickname") String nickname);

	static <T> T copy(Object source, T target) { org.springframework.beans.BeanUtils.copyProperties(source, target); return target; }

}
