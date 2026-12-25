package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.OperationLogDao;
import ynu.blog.entity.OperationLog;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.UserAgentDTO;

import ynu.blog.service.OperationLogService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.UserAgentUtils;

import java.util.List;

/**
 * @Description: 操作日志业务层实现
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {
	
	@Autowired
	OperationLogDao operationLogDao;
	@Autowired
	UserAgentUtils userAgentUtils;

	@Override
	public List<OperationLog> getOperationLogListByDate(String startDate, String endDate) {
		return operationLogDao.getOperationLogListByDate(startDate, endDate);
	}

	@Override
	public Page<OperationLog> getOperationLogPageByDate(String startDate, String endDate, Pageable pageable) {
		return operationLogDao.findPageByDate(DateTimeUtils.parseDateTime(startDate), DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveOperationLog(OperationLog log) {
		String ipSource = IpAddressUtils.getCityInfo(log.getIp());
		UserAgentDTO userAgentDTO = userAgentUtils.parseOsAndBrowser(log.getUserAgent());
		log.setIpSource(ipSource);
		log.setOs(userAgentDTO.getOs());
		log.setBrowser(userAgentDTO.getBrowser());
		if (operationLogDao.saveOperationLog(log) != 1) {
			throw new PersistenceException("日志添加失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteOperationLogById(Long id) {
		if (operationLogDao.deleteOperationLogById(id) != 1) {
			throw new PersistenceException("删除日志失败");
		}
	}
}
