package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.About;

import java.util.List;

/**
 * @Description: 关于我持久层接口
 */

public interface AboutDao extends JpaRepository<About, Long>{

	@Query("SELECT a FROM About a ORDER BY a.id")
	List<About> getList();

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE About a SET a.value = :value WHERE a.nameEn = :nameEn")
	int updateAbout(@Param("nameEn") String nameEn, @Param("value") String value);

	@Query("SELECT a.value FROM About a WHERE a.nameEn = 'commentEnabled'")
	String getAboutCommentEnabled();
}
