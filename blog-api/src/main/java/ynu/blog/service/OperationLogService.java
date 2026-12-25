package ynu.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import ynu.blog.entity.OperationLog;

import java.util.List;

public interface OperationLogService {
	List<OperationLog> getOperationLogListByDate(String startDate, String endDate);

	Page<OperationLog> getOperationLogPageByDate(String startDate, String endDate, Pageable pageable);

	@Async
	void saveOperationLog(OperationLog log);

	void deleteOperationLogById(Long id);
}
