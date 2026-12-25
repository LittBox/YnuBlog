package ynu.blog.dao;


import ynu.blog.entity.VisitRecord;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * @Description: 访问记录持久层接口
 */

public interface VisitRecordDao  extends JpaRepository<VisitRecord, Long>{

	default List<VisitRecord> getVisitRecordListByLimit(Integer limit) { if (limit == null || limit <= 0) return List.of(); return findAll(org.springframework.data.domain.PageRequest.of(0, limit, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "id"))).getContent(); }

	@Transactional
	default int saveVisitRecord(VisitRecord visitRecord) { saveAndFlush(visitRecord); return 1; }

}
