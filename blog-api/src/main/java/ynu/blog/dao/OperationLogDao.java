package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.OperationLog;

import java.util.Date;
import java.util.List;

/**
 * @Description: 操作日志持久层接口
 */

public interface OperationLogDao extends JpaRepository<OperationLog, Long>{

	default List<OperationLog> getOperationLogListByDate(String startDate, String endDate) { return findPageByDate(ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	@Transactional
	default int saveOperationLog(OperationLog log) { saveAndFlush(log); return 1; }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM OperationLog e WHERE e.id = :id")
	int deleteOperationLogById(@Param("id") Long id);

	@Query("SELECT e FROM OperationLog e WHERE (:startDate IS NULL OR e.createTime >= :startDate) AND (:endDate IS NULL OR e.createTime <= :endDate) ORDER BY e.createTime DESC")
	Page<OperationLog> findPageByDate(@Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);

	default List<OperationLog> getOperationLogListByDate(Date startDate, Date endDate) { return findPageByDate(startDate,endDate,Pageable.unpaged()).getContent(); }
}
