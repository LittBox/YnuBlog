package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ynu.blog.constant.RedisKeyConstants;
import ynu.blog.dao.VisitorDao;
import ynu.blog.entity.Visitor;
import ynu.blog.exception.PersistenceException;
import ynu.blog.model.dto.UserAgentDTO;
import ynu.blog.model.dto.VisitLogUuidTime;

import ynu.blog.service.RedisService;
import ynu.blog.service.VisitorService;
import ynu.blog.util.DateTimeUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.UserAgentUtils;

import java.util.List;

/**
 * @Description: 访客统计业务层实现
 */
@Service
public class VisitorServiceImpl implements VisitorService {
	@Autowired
	VisitorDao visitorDao;

	@Autowired
	RedisService redisService;
	@Autowired
	UserAgentUtils userAgentUtils;

	@Override
	public List<Visitor> getVisitorListByDate(String startDate, String endDate) {
		return visitorDao.getVisitorListByDate(startDate, endDate);
	}

	@Override
	public Page<Visitor> getVisitorPageByDate(String startDate, String endDate, Pageable pageable) {
		return visitorDao.findPageByLastTime(DateTimeUtils.parseDateTime(startDate), DateTimeUtils.parseDateTime(endDate), pageable);
	}

	@Override
	public List<String> getNewVisitorIpSourceByYesterday() {
		return visitorDao.getNewVisitorIpSourceByYesterday();
	}

	@Override
	public boolean hasUUID(String uuid) {
		return visitorDao.hasUUID(uuid) != 0;
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveVisitor(Visitor visitor) {
		String ipSource = IpAddressUtils.getCityInfo(visitor.getIp());
		UserAgentDTO userAgentDTO = userAgentUtils.parseOsAndBrowser(visitor.getUserAgent());
		visitor.setIpSource(ipSource);
		visitor.setOs(userAgentDTO.getOs());
		visitor.setBrowser(userAgentDTO.getBrowser());
		if (visitorDao.saveVisitor(visitor) != 1) {
			throw new PersistenceException("访客添加失败");
		}
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void updatePVAndLastTimeByUUID(VisitLogUuidTime dto) {
		visitorDao.updatePVAndLastTimeByUUID(dto);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void deleteVisitor(Long id, String uuid) {
		//删除Redis中该访客的uuid
		redisService.deleteValueBySet(RedisKeyConstants.IDENTIFICATION_SET, uuid);
		if (visitorDao.deleteVisitorById(id) != 1) {
			throw new PersistenceException("删除访客失败");
		}
	}
}
