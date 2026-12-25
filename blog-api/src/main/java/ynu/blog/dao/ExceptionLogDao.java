package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.ExceptionLog;

import java.util.Date;
import java.util.List;

/**
 * @Description: 异常日志持久层接口
 */

public interface ExceptionLogDao extends JpaRepository<ExceptionLog, Long> {

	default List<ExceptionLog> getExceptionLogListByDate(String startDate, String endDate) { return findPageByDate(ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM ExceptionLog e WHERE e.id = :id")
	int deleteExceptionLogById(@Param("id") Long id);

	@Query("SELECT e FROM ExceptionLog e " +
			"WHERE (:startDate IS NULL OR e.createTime >= :startDate) AND (:endDate IS NULL OR e.createTime <= :endDate) " +
			"ORDER BY e.createTime DESC")
	Page<ExceptionLog> findPageByDate(
			@Param("startDate") Date startDate,
			@Param("endDate") Date endDate,
			Pageable pageable);


	default List<ExceptionLog> getExceptionLogListByDate(Date startDate, Date endDate) { return findPageByDate(startDate,endDate,Pageable.unpaged()).getContent(); }
}
