package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import ynu.blog.entity.LoginLog;

import java.util.List;

public interface LoginLogService {
	List<LoginLog> getLoginLogListByDate(String startDate, String endDate);

	Page<LoginLog> getLoginLogPageByDate(String startDate, String endDate, Pageable pageable);

	@Async
	void saveLoginLog(LoginLog log);

	void deleteLoginLogById(Long id);
}
