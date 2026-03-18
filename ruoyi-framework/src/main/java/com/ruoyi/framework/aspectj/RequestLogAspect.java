package com.ruoyi.framework.aspectj;

import java.util.Set;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;
import com.google.common.collect.Sets;
import com.ruoyi.common.context.HttpContextHolder;
import com.ruoyi.common.core.domain.HttpLog;
import com.ruoyi.framework.manager.AsyncManager;
import com.ruoyi.framework.manager.factory.AsyncHttpLog;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 请求日志拦截器
 * @author wind
 */
@Slf4j
@Aspect
@Component
@ConditionalOnProperty(prefix = "ruoyi", name = "requestLogEnabled", havingValue = "true", matchIfMissing = false)
public class RequestLogAspect
{
    @Pointcut("execution(public * com.ruoyi.*.controller..*Controller.*(..))")
    public void controllerPointcut()
    {
    }

    @Before("controllerPointcut()")
    public void doBefore(JoinPoint joinPoint) throws Throwable
    {
        Signature signature = joinPoint.getSignature();
        String name = signature.getName();
        String className = StrUtil.format("{}.{}",
                signature.getDeclaringTypeName(), name);
        Object[] args = joinPoint.getArgs();
        Object[] arguments = new Object[args.length];
        for (int i = 0; i < args.length; i++)
        {
            if (args[i] instanceof ServletRequest
                    || args[i] instanceof ServletResponse
                    || args[i] instanceof MultipartFile
                    || args[i] instanceof MultipartFile[])
            {
                continue;
            }
            arguments[i] = args[i];
        }
        Set<String> excludeProperties = Sets.newHashSet("password", "file",
                "files");
        SimplePropertyPreFilter filter = new SimplePropertyPreFilter();
        filter.getExcludes().addAll(excludeProperties);
        String params = JSON.toJSONString(arguments, filter);
        HttpLog httpLog = HttpContextHolder.getHttpLog();
        if (httpLog != null)
        {
            httpLog.setParams(params);
            httpLog.setClassName(className);
        }
    }

    @Around("controllerPointcut()")
    public Object doAround(ProceedingJoinPoint proceedingJoinPoint)
            throws Throwable
    {
        Object result = proceedingJoinPoint.proceed();
        HttpLog httpLog = HttpContextHolder.getHttpLog();
        if (httpLog != null)
        {
            httpLog.setEndTime(System.currentTimeMillis());
            AsyncManager.me().execute(AsyncHttpLog.printLog(httpLog, result));
        }
        return result;
    }
    // @AfterReturning(returning = "res", pointcut = "controllerPointcut()")
    // public void doAfterReturning(Object res)
    // {
    // HttpLog httpLog = HttpContextHolder.getHttpLog();
    // if (httpLog != null)
    // {
    // httpLog.setEndTime(System.currentTimeMillis());
    // httpLog.setResult(JSON.toJSONString(res));
    // log.info(httpLog.getLogStr());
    // }
    // }
}
