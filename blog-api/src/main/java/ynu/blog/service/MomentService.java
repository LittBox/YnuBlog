package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ynu.blog.entity.Moment;

import java.util.List;

public interface MomentService {
	List<Moment> getMomentList();

	Page<Moment> getMomentPage(Pageable pageable);

	Page<Moment> getMomentVOList(Pageable pageable, boolean adminIdentity);

	void addLikeByMomentId(Long momentId);

	void updateMomentPublishedById(Long momentId, Boolean published);

	Moment getMomentById(Long id);

	void deleteMomentById(Long id);

	void saveMoment(Moment moment);

	void updateMoment(Moment moment);
}
