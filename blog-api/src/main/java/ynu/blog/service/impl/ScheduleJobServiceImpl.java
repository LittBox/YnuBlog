package ynu.blog.service.impl;

import org.quartz.CronTrigger;
import org.quartz.Scheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.ScheduleJobLogDao;
import ynu.blog.dao.ScheduleJobDao;
import ynu.blog.entity.ScheduleJob;
import ynu.blog.entity.ScheduleJobLog;
import ynu.blog.exception.PersistenceException;

import ynu.blog.service.ScheduleJobService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.quartz.ScheduleUtils;

import jakarta.annotation.PostConstruct;
import java.util.List;

/**
 * @Description: 定时任务业务层实现
 */
@Service
public class ScheduleJobServiceImpl implements ScheduleJobService {
	@Autowired
	Scheduler scheduler;

	@Autowired
	ScheduleJobDao schedulerJobDao;

	@Autowired
	ScheduleJobLogDao scheduleJobLogDao;
	

	/**
	 * 项目启动时，初始化定时器
	 */
	@PostConstruct
	public void init() {
		List<ScheduleJob> scheduleJobList = getJobList();
		for (ScheduleJob scheduleJob : scheduleJobList) {
			CronTrigger cronTrigger = ScheduleUtils.getCronTrigger(scheduler, scheduleJob.getJobId());
			//如果不存在，则创建
			if (cronTrigger == null) {
				ScheduleUtils.createScheduleJob(scheduler, scheduleJob);
			} else {
				ScheduleUtils.updateScheduleJob(scheduler, scheduleJob);
			}
		}
	}

	@Override
	public List<ScheduleJob> getJobList() {
		return schedulerJobDao.getJobList();
	}

	@Override
	public Page<ScheduleJob> getJobPage(Pageable pageable) {
		return schedulerJobDao.findAll(pageable);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveJob(ScheduleJob scheduleJob) {
		if (schedulerJobDao.saveJob(scheduleJob) != 1) {
			throw new PersistenceException("添加失败");
		}
		ScheduleUtils.createScheduleJob(scheduler, scheduleJob);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateJob(ScheduleJob scheduleJob) {
		if (schedulerJobDao.updateJob(scheduleJob) != 1) {
			throw new PersistenceException("更新失败");
		}
		ScheduleUtils.updateScheduleJob(scheduler, scheduleJob);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteJobById(Long jobId) {
		ScheduleUtils.deleteScheduleJob(scheduler, jobId);
		if (schedulerJobDao.deleteJobById(jobId) != 1) {
			throw new PersistenceException("删除失败");
		}
	}

	@Override
	public void runJobById(Long jobId) {
		ScheduleUtils.run(scheduler, schedulerJobDao.getJobById(jobId));
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updateJobStatusById(Long jobId, Boolean status) {
		if (status) {
			ScheduleUtils.resumeJob(scheduler, jobId);
		} else {
			ScheduleUtils.pauseJob(scheduler, jobId);
		}
		if (schedulerJobDao.updateJobStatusById(jobId, status) != 1) {
			throw new PersistenceException("修改失败");
		}
	}

	@Override
	public List<ScheduleJobLog> getJobLogListByDate(String startDate, String endDate) {
		return scheduleJobLogDao.getJobLogListByDate(startDate, endDate);
	}

	@Override
	public Page<ScheduleJobLog> getJobLogPageByDate(String startDate, String endDate, Pageable pageable) {
		return scheduleJobLogDao.findPageByDate(DateTimeUtils.parseDateTime(startDate), DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveJobLog(ScheduleJobLog jobLog) {
		if (scheduleJobLogDao.saveJobLog(jobLog) != 1) {
			throw new PersistenceException("日志添加失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteJobLogByLogId(Long logId) {
		if (scheduleJobLogDao.deleteJobLogByLogId(logId) != 1) {
			throw new PersistenceException("日志删除失败");
		}
	}
}
