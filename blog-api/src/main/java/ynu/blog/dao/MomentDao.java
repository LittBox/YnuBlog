package ynu.blog.dao;


import ynu.blog.entity.Moment;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * @Description: 博客动态持久层接口
 */

public interface MomentDao extends JpaRepository<Moment, Long> {

	@Query("SELECT m FROM Moment m ORDER BY m.createTime DESC")
	List<Moment> getMomentList();

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Moment m SET m.likes = COALESCE(m.likes,0)+1 WHERE m.id = :momentId")
	int addLikeByMomentId(@Param("momentId") Long momentId);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE Moment m SET m.published = :published WHERE m.id = :momentId")
	int updateMomentPublishedById(@Param("momentId") Long momentId, @Param("published") Boolean published);

	Moment getMomentById(Long id);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Moment m WHERE m.id = :id")
	int deleteMomentById(@Param("id") Long id);

	@Transactional
	default int saveMoment(Moment moment) { saveAndFlush(moment); return 1; }

	@Transactional
	default int updateMoment(Moment moment) { if (moment.getId() == null || !existsById(moment.getId())) return 0; saveAndFlush(moment); return 1; }


	@Query("SELECT m FROM Moment m WHERE (:published IS NULL OR m.published = :published)")
	Page<Moment> findPageByPublished(@Param("published") Boolean published, Pageable pageable);

	
}
