package ynu.blog.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

/**
 * @Description: 定时任务日志
 */
@NoArgsConstructor
@Data
@Table(name = "schedule_job_log")
@Entity
public class ScheduleJobLog {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long logId;//日志id
	private Long jobId;//任务id
	private String beanName;//spring bean名称
	private String methodName;//方法名
	private String params;//参数
	private Boolean status;//任务执行结果
	private String error;//异常信息
	private Integer times;//耗时(单位：毫秒)
	private Date createTime;//创建时间
}
