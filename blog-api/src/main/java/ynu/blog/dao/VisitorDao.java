package ynu.blog.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ynu.blog.entity.Visitor;
import ynu.blog.model.dto.VisitLogUuidTime;

import java.util.Date;
import java.util.List;

/**
 * @Description: 访客统计持久层接口
 */

public interface VisitorDao extends JpaRepository<Visitor, Long> {

	default List<Visitor> getVisitorListByDate(String startDate, String endDate) { return findPageByLastTime(ynu.blog.util.DateTimeUtils.parseDateTime(startDate), ynu.blog.util.DateTimeUtils.parseDateTime(endDate), Pageable.unpaged()).getContent(); }

	@Query(value = "SELECT ip_source FROM visitor WHERE create_time >= CURRENT_DATE - INTERVAL 1 DAY AND create_time < CURRENT_DATE", nativeQuery = true)
	List<String> getNewVisitorIpSourceByYesterday();

	@Query("SELECT COUNT(v) FROM Visitor v WHERE v.uuid = :uuid")
	int hasUUID(@Param("uuid") String uuid);

	@Transactional
	default int saveVisitor(Visitor visitor) { saveAndFlush(visitor); return 1; }

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Visitor v SET v.pv = COALESCE(v.pv,0)+1, v.lastTime = CASE WHEN v.lastTime IS NULL OR v.lastTime < :#{#dto.createTime} THEN :#{#dto.createTime} ELSE v.lastTime END WHERE v.uuid = :#{#dto.uuid}")
	int updatePVAndLastTimeByUUID(@Param("dto") VisitLogUuidTime dto);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Visitor v WHERE v.id = :id")
	int deleteVisitorById(@Param("id") Long id);

	@Query("SELECT e FROM Visitor e WHERE (:startDate IS NULL OR e.lastTime >= :startDate) AND (:endDate IS NULL OR e.lastTime <= :endDate) ORDER BY e.lastTime DESC")
	Page<Visitor> findPageByLastTime(@Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);
}
