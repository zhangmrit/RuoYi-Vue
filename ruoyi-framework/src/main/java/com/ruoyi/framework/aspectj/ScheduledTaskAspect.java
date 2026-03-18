package com.ruoyi.framework.aspectj;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import com.ruoyi.common.utils.trace.TraceIdUtil;

/**
 * 给@Scheduled 注解的方法添加 traceId 支持
 * @author wind
 */
@Aspect
@Component
public class ScheduledTaskAspect
{
    @Before("@annotation(org.springframework.scheduling.annotation.Scheduled)")
    public void beforeScheduledTask(JoinPoint joinPoint)
    {
        // 在任务开始前设置 traceId
        TraceIdUtil.setTraceIdIfAbsent();
    }

    @After("@annotation(org.springframework.scheduling.annotation.Scheduled)")
    public void afterScheduledTask(JoinPoint joinPoint)
    {
        // 在任务结束后清除 traceId
        TraceIdUtil.clearTraceId();
    }
}