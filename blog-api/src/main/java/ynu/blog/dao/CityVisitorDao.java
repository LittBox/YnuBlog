package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.CityVisitor;
import java.util.List;

/**
 * @Description: 城市访客数量统计持久层接口
 */

public interface CityVisitorDao extends JpaRepository<CityVisitor, String>{

	@Query("SELECT c FROM CityVisitor c ORDER BY c.uv DESC")
	List<CityVisitor> getCityVisitorList();

	@Transactional
	default int saveCityVisitor(CityVisitor cityVisitor) { saveAndFlush(cityVisitor); return 1; }

}
