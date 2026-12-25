package ynu.blog.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ynu.blog.dao.CityVisitorDao;
import ynu.blog.entity.CityVisitor;
import ynu.blog.service.CityVisitorService;

/**
 * @Description: 城市访客数量统计业务层实现
 */
@Service
public class CityVisitorServiceImpl implements CityVisitorService {
	@Autowired
	CityVisitorDao cityVisitorDao;

	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveCityVisitor(CityVisitor cityVisitor) {
		cityVisitorDao.saveCityVisitor(cityVisitor);
	}
}
