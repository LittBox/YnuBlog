package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.VisitLog;
import ynu.blog.model.dto.VisitLogUuidTime;

import java.util.Date;
import java.util.List;

/**
 * @Description: 访问日志持久层接口
 */

public interface VisitLogDao extends JpaRepository<VisitLog, Long> {

	default List<VisitLog> getVisitLogListByUUIDAndDate(String uuid, String startDate, String endDate) { return findPage(uuid, ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	default List<VisitLogUuidTime> getUUIDAndCreateTimeByYesterday() { return yesterdayLogs().stream().map(v -> { VisitLogUuidTime d = new VisitLogUuidTime(); org.springframework.beans.BeanUtils.copyProperties(v,d); return d; }).toList(); }
	@Query(value="SELECT * FROM visit_log WHERE create_time >= CURRENT_DATE - INTERVAL 1 DAY AND create_time < CURRENT_DATE", nativeQuery=true)
	List<VisitLog> yesterdayLogs();


	@Transactional
	default int saveVisitLog(VisitLog log) { saveAndFlush(log); return 1; }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM VisitLog v WHERE v.id = :id")
	int deleteVisitLogById(@Param("id") Long id);

	@Query(value = "SELECT COUNT(*) FROM visit_log " +
			"WHERE DATE(create_time) = CURDATE()", nativeQuery = true)
	int countVisitLogByToday();

	@Query("SELECT v FROM VisitLog v WHERE (:uuid IS NULL OR :uuid = '' OR v.uuid = :uuid) AND (:startDate IS NULL OR v.createTime >= :startDate) AND (:endDate IS NULL OR v.createTime <= :endDate) ORDER BY v.createTime DESC")
	Page<VisitLog> findPage(@Param("uuid") String uuid, @Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);
}
