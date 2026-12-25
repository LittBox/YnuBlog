package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ynu.blog.entity.Tag;
import ynu.blog.model.vo.TagBlogCount;

import java.util.List;

/**
 * @Description: 博客标签持久层接口
 */

public interface TagDao extends JpaRepository<Tag, Long> {

	@Query("SELECT t FROM Tag t ORDER BY t.id DESC")
	List<Tag> getTagList();

	default List<Tag> getTagListNotId() { return getTagList().stream().map(t -> { Tag v = new Tag(); v.setName(t.getName()); v.setColor(t.getColor()); return v; }).toList(); }

	@Query("SELECT t FROM Blog b JOIN b.tags t WHERE b.id = :blogId")
	List<Tag> getTagListByBlogId(@Param("blogId") Long blogId);

	@Transactional
	default int saveTag(Tag tag) { saveAndFlush(tag); return 1; }


	Tag getTagById(Long id);

	Tag getTagByName(String name);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM Tag t WHERE t.id = :id")
	int deleteTagById(@Param("id") Long id);

	@Transactional
	default int updateTag(Tag tag) { if (tag.getId() == null || !existsById(tag.getId())) return 0; saveAndFlush(tag); return 1; }

	default List<TagBlogCount> getTagBlogCount() { return tagCounts().stream().map(r -> { TagBlogCount v = new TagBlogCount(); v.setId(((Number)r[0]).longValue()); v.setValue(Math.toIntExact(((Number)r[1]).longValue())); return v; }).toList(); }
	@Query("SELECT t.id, COUNT(b) FROM Blog b JOIN b.tags t GROUP BY t.id ORDER BY t.id DESC")
	List<Object[]> tagCounts();

}
