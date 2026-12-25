package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.SiteSetting;

import java.util.List;

/**
 * @Description: 站点设置持久层接口
 */

public interface SiteSettingDao extends JpaRepository<SiteSetting, Long> {

	@Query("SELECT s FROM SiteSetting s ORDER BY s.id")
	List<SiteSetting> getList();

	@Query("SELECT s FROM SiteSetting s WHERE s.nameEn IN ('friendContent','friendCommentEnabled')")
	List<SiteSetting> getFriendInfo();

	@Query("SELECT s.value FROM SiteSetting s WHERE s.nameEn = 'webTitleSuffix'")
	String getWebTitleSuffix();

	@Transactional
	default int updateSiteSetting(SiteSetting siteSetting) { if (siteSetting.getId() == null || !existsById(siteSetting.getId())) return 0; saveAndFlush(siteSetting); return 1; }


	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM SiteSetting s WHERE s.id = :id")
	int deleteSiteSettingById(@Param("id") Integer id);

	@Transactional
	default int saveSiteSetting(SiteSetting siteSetting) { saveAndFlush(siteSetting); return 1; }


	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE SiteSetting s SET s.value = :content WHERE s.nameEn = 'friendContent'")
	int updateFriendInfoContent(@Param("content") String content);

	default int updateFriendInfoCommentEnabled(Boolean commentEnabled) { return updateFriendCommentValue(Boolean.TRUE.equals(commentEnabled) ? "1" : "0"); }
	@Transactional
	@Modifying
	@Query("UPDATE SiteSetting s SET s.value = :value WHERE s.nameEn = 'friendCommentEnabled'")
	int updateFriendCommentValue(@Param("value") String value);

}
