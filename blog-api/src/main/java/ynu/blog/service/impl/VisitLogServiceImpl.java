package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.VisitLogDao;
import ynu.blog.entity.VisitLog;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.UserAgentDTO;
import ynu.blog.model.dto.VisitLogUuidTime;

import ynu.blog.service.VisitLogService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.UserAgentUtils;

import java.util.List;

/**
 * @Description: 访问日志业务层实现
 */
@Service
public class VisitLogServiceImpl implements VisitLogService {
	@Autowired
	VisitLogDao visitLogDao;

	@Autowired
	UserAgentUtils userAgentUtils;

	@Override
	public List<VisitLog> getVisitLogListByUUIDAndDate(String uuid, String startDate, String endDate) {
		return visitLogDao.getVisitLogListByUUIDAndDate(uuid, startDate, endDate);
	}

	@Override
	public Page<VisitLog> getVisitLogPageByUUIDAndDate(String uuid, String startDate, String endDate, Pageable pageable) {
		return visitLogDao.findPage(uuid, DateTimeUtils.parseDateTime(startDate), DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Override
	public List<VisitLogUuidTime> getUUIDAndCreateTimeByYesterday() {
		return visitLogDao.getUUIDAndCreateTimeByYesterday();
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveVisitLog(VisitLog log) {
		String ipSource = IpAddressUtils.getCityInfo(log.getIp());
		UserAgentDTO userAgentDTO = userAgentUtils.parseOsAndBrowser(log.getUserAgent());
		log.setIpSource(ipSource);
		log.setOs(userAgentDTO.getOs());
		log.setBrowser(userAgentDTO.getBrowser());
		if (visitLogDao.saveVisitLog(log) != 1) {
			throw new PersistenceException("日志添加失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteVisitLogById(Long id) {
		if (visitLogDao.deleteVisitLogById(id) != 1) {
			throw new PersistenceException("删除日志失败");
		}
	}
}
