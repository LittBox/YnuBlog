package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.LoginLogDao;
import ynu.blog.entity.LoginLog;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.UserAgentDTO;

import ynu.blog.service.LoginLogService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.UserAgentUtils;

import java.util.List;

/**
 * @Description: 登录日志业务层实现
 */
@Service
public class LoginLogServiceImpl implements LoginLogService {
	@Autowired
	LoginLogDao loginLogMapper;
	@Autowired
	LoginLogDao loginLogDao;
	@Autowired
	UserAgentUtils userAgentUtils;

	@Override
	public List<LoginLog> getLoginLogListByDate(String startDate, String endDate) {
		return loginLogMapper.getLoginLogListByDate(startDate, endDate);
	}

	@Override
	public Page<LoginLog> getLoginLogPageByDate(String startDate, String endDate, Pageable pageable) {
		return loginLogDao.findPageByDate(DateTimeUtils.parseDateTime(startDate), DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveLoginLog(LoginLog log) {
		String ipSource = IpAddressUtils.getCityInfo(log.getIp());
		UserAgentDTO userAgentDTO = userAgentUtils.parseOsAndBrowser(log.getUserAgent());
		log.setIpSource(ipSource);
		log.setOs(userAgentDTO.getOs());
		log.setBrowser(userAgentDTO.getBrowser());
		if (loginLogMapper.saveLoginLog(log) != 1) {
			throw new PersistenceException("日志添加失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteLoginLogById(Long id) {
		if (loginLogMapper.deleteLoginLogById(id) != 1) {
			throw new PersistenceException("删除日志失败");
		}
	}
}
