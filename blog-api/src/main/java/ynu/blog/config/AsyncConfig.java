package ynu.blog.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 全局异步任务配置
 *
 * @date 2026-12-25
 */
@EnableAsync
@Configuration(proxyBeanMethods = false)
public class AsyncConfig {
}