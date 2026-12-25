package ynu.blog.aspect;

import jakarta.servlet.http.HttpServletRequest;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import ynu.blog.annotation.OperationLogger;
import ynu.blog.annotation.VisitLogger;
import ynu.blog.entity.ExceptionLog;
import ynu.blog.service.ExceptionLogService;
import ynu.blog.util.AopUtils;
import ynu.blog.util.IpAddressUtils;
import ynu.blog.util.StringUtils;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * AOP 异常日志记录
 */
@Aspect
@Component
public class ExceptionLogAspect {

    private final ExceptionLogService exceptionLogService;
    private final JsonMapper jsonMapper;

    public ExceptionLogAspect(ExceptionLogService exceptionLogService, JsonMapper jsonMapper) {
        this.exceptionLogService = exceptionLogService;
        this.jsonMapper = jsonMapper;
    }

    /**
     * 配置切入点
     */
    @Pointcut("execution(* ynu.blog.controller..*.*(..))")
    public void logPointcut() {
    }

    /**
     * 异常发生后记录日志
     */
    @AfterThrowing(value = "logPointcut()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Exception e) {
        ExceptionLog log = handleLog(joinPoint, e);
        exceptionLogService.saveExceptionLog(log);
    }

    /**
     * 设置 ExceptionLog 对象属性
     */
    private ExceptionLog handleLog(JoinPoint joinPoint, Exception e) {

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return new ExceptionLog(
                    "", "", getDescriptionFromAnnotations(joinPoint),
                    StringUtils.getStackTrace(e), "", ""
            );
        }

        HttpServletRequest request = attributes.getRequest();

        String uri = request.getRequestURI();
        String method = request.getMethod();
        String ip = IpAddressUtils.getIpAddress(request);
        String userAgent = request.getHeader("User-Agent");

        String description = getDescriptionFromAnnotations(joinPoint);
        String error = StringUtils.getStackTrace(e);

        ExceptionLog log = new ExceptionLog(
                uri, method, description, error, ip, userAgent
        );

        Map<String, Object> requestParams = AopUtils.getRequestParams(joinPoint);

        log.setParam(
                StringUtils.substring(
                        jsonMapper.writeValueAsString(requestParams),
                        0,
                        2000
                )
        );

        return log;
    }

    /**
     * 获取操作描述
     */
    private String getDescriptionFromAnnotations(JoinPoint joinPoint) {

        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();

        OperationLogger operationLogger =
                method.getAnnotation(OperationLogger.class);

        if (operationLogger != null) {
            return operationLogger.value();
        }

        VisitLogger visitLogger =
                method.getAnnotation(VisitLogger.class);

        if (visitLogger != null) {
            return visitLogger.value().getBehavior();
        }

        return "";
    }
}