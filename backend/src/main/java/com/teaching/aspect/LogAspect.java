package com.teaching.aspect;

import com.teaching.common.LogOperation;
import com.teaching.dao.OperationLogMapper;
import com.teaching.entity.OperationLog;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Aspect
@Component
public class LogAspect {

    private final HttpServletRequest request;
    private final OperationLogMapper operationLogMapper;

    public LogAspect(HttpServletRequest request, OperationLogMapper operationLogMapper) {
        this.request = request;
        this.operationLogMapper = operationLogMapper;
    }

    @Around("@annotation(logOperation)")
    public Object around(ProceedingJoinPoint pjp, LogOperation logOperation) throws Throwable {
        boolean success = true;
        try {
            return pjp.proceed();
        } catch (Throwable t) {
            success = false;
            throw t;
        } finally {
            try {
                OperationLog log = new OperationLog();
                // 优先从 request attribute 获取（拦截器设置），
                // 若为 null 则尝试从请求体中提取（适配登录等被排除拦截的接口）
                String username = (String) request.getAttribute("username");
                if (username == null) {
                    Object[] args = pjp.getArgs();
                    for (Object arg : args) {
                        if (arg instanceof Map) {
                            Object u = ((Map<?, ?>) arg).get("username");
                            if (u != null) {
                                username = u.toString();
                                break;
                            }
                        }
                    }
                }
                log.setUsername(username != null ? username : "anonymous");
                log.setModule(logOperation.module());
                log.setAction(logOperation.action());
                log.setDescription(success ? logOperation.description()
                        : logOperation.description() + " - 失败");
                log.setIp(getClientIp(request));
                log.setCreateTime(LocalDateTime.now());
                operationLogMapper.insert(log);
            } catch (Exception ignored) {
                // 日志记录失败不影响业务操作
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
