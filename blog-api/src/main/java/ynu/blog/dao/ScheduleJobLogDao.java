package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.ScheduleJobLog;

import java.util.Date;
import java.util.List;

/**
 * @Description: 定时任务日志持久层接口
 */

public interface ScheduleJobLogDao extends JpaRepository<ScheduleJobLog, Long>{

	default List<ScheduleJobLog> getJobLogListByDate(String startDate, String endDate) { return findPageByDate(ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	@Transactional
	default int saveJobLog(ScheduleJobLog jobLog) { saveAndFlush(jobLog); return 1; }


	@Query("SELECT e FROM ScheduleJobLog e WHERE (:startDate IS NULL OR e.createTime >= :startDate) AND (:endDate IS NULL OR e.createTime <= :endDate) ORDER BY e.createTime DESC")
	Page<ScheduleJobLog> findPageByDate(@Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM ScheduleJobLog e WHERE e.logId = :logId")
	int deleteJobLogByLogId(@Param("logId") Long logId);
}


