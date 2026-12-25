package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.ExceptionLogDao;
import ynu.blog.entity.ExceptionLog;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.UserAgentDTO;

import ynu.blog.service.ExceptionLogService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.UserAgentUtils;

import java.util.List;

/**
 * @Description: 异常日志业务层实现
 */
@Service
public class ExceptionLogServiceImpl implements ExceptionLogService {

	@Autowired
	UserAgentUtils userAgentUtils;

	@Autowired
	ExceptionLogDao exceptionLogDao;

	@Override
	public List<ExceptionLog> getExceptionLogListByDate(
			String startDate, String endDate) {
		return exceptionLogDao.getExceptionLogListByDate(
				DateTimeUtils.parseDateTime(startDate),
				DateTimeUtils.parseDateTime(endDate));
	}

	@Override
	public Page<ExceptionLog> getExceptionLogPageByDate(String startDate, String endDate, Pageable pageable) {
		return exceptionLogDao.findPageByDate(DateTimeUtils.parseDateTime(startDate),
				DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveExceptionLog(ExceptionLog log) {
		String ipSource = IpAddressUtils.getCityInfo(log.getIp());

		UserAgentDTO userAgentDTO = userAgentUtils.parseOsAndBrowser(log.getUserAgent());

		log.setIpSource(ipSource);
		log.setOs(userAgentDTO.getOs());
		log.setBrowser(userAgentDTO.getBrowser());

		// 使用 JPA 保存异常日志，持久化失败时由异常触发事务回滚
		exceptionLogDao.save(log);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteExceptionLogById(Long id) {
		if (exceptionLogDao.deleteExceptionLogById(id) != 1) {
			throw new PersistenceException("删除日志失败");
		}
	}
}
