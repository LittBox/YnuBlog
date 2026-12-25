package ynu.blog.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



import ynu.blog.entity.ScheduleJob;

import java.util.List;

/**
 * @Description: 定时任务持久层接口
 */

public interface ScheduleJobDao extends JpaRepository<ScheduleJob, Long>{

	@Query("SELECT j FROM ScheduleJob j ORDER BY j.jobId DESC")
	List<ScheduleJob> getJobList();

	@Query("SELECT j FROM ScheduleJob j WHERE j.jobId = :jobId")
	ScheduleJob getJobById(@Param("jobId") Long jobId);

	@Transactional
	default int saveJob(ScheduleJob scheduleJob) { saveAndFlush(scheduleJob); return 1; }

	@Transactional
	default int updateJob(ScheduleJob scheduleJob) { if (scheduleJob.getJobId() == null || !existsById(scheduleJob.getJobId())) return 0; saveAndFlush(scheduleJob); return 1; }


	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("DELETE FROM ScheduleJob j WHERE j.jobId = :jobId")
	int deleteJobById(@Param("jobId") Long jobId);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("UPDATE ScheduleJob j SET j.status = :status WHERE j.jobId = :jobId")
	int updateJobStatusById(@Param("jobId") Long jobId, @Param("status") Boolean status);
}
