package ynu.blog.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.User;

/**
 * @Description: 用户持久层接口
 */

public interface UserDao  extends JpaRepository<User, Long> {
	User findByUsername(String username);

	Optional<User> findById(Long id);

	@Transactional
	default int updateUserByUsername(String username, User user) { User current = findByUsername(username); if (current == null) return 0; current.setUsername(user.getUsername()); current.setPassword(user.getPassword()); current.setUpdateTime(new java.util.Date()); saveAndFlush(current); return 1; }

}
