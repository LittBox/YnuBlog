package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.LoginLog;

import java.util.Date;
import java.util.List;

/**
 * @Description: 登录日志持久层接口
 */

public interface LoginLogDao extends JpaRepository<LoginLog, Long>{

	default List<LoginLog> getLoginLogListByDate(String startDate, String endDate) { return findPageByDate(ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	@Transactional
	default int saveLoginLog(LoginLog log) { saveAndFlush(log); return 1; }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM LoginLog e WHERE e.id = :id")
	int deleteLoginLogById(@Param("id") Long id);

	@Query("SELECT e FROM LoginLog e WHERE (:startDate IS NULL OR e.createTime >= :startDate) AND (:endDate IS NULL OR e.createTime <= :endDate) ORDER BY e.createTime DESC")
	Page<LoginLog> findPageByDate(@Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);
}
