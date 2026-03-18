package com.ruoyi.common.utils.trace;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;

import org.slf4j.MDC;
import com.ruoyi.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 链路ID工具类
 *
 * @author wind
 */
@Slf4j
public class TraceIdUtil
{
    public static final String TRACE_ID = "TRACE_ID";

    public static String generateTraceId()
    {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 如果MDC中没有traceId，则生成一个新的traceId并设置到MDC中，确保每个请求都有一个唯一的traceId
     */
    public static void setTraceIdIfAbsent()
    {
        String mdcTraceId = MDC.get(TRACE_ID);
        if (StringUtils.isBlank(mdcTraceId))
        {
            mdcTraceId = generateTraceId();
            MDC.put(TRACE_ID, mdcTraceId);
        }
    }

    /**
     * 设置指定的traceId
     * @param traceId 
     */
    public static void setTraceId(String traceId)
    {
        if (StringUtils.isNotBlank(traceId))
        {
            MDC.put(TRACE_ID, traceId);
        }
    }

    /**
     * 移除MDC中的traceId，通常在请求结束时调用，避免内存泄漏
     */
    public static void removeTraceId()
    {
        MDC.remove(TRACE_ID);
    }

    /**
     * 请求结束时彻底清除MDC中的数据，避免内存泄漏
     */
    public static void clearTraceId()
    {
        MDC.clear();
    }

    /**
     * 用于父线程向线程池中提交任务时，将自身MDC中的数据复制给子线程
     *
     * @param callable
     * @param context
     * @param <T>
     * @return
     */
    public static <T> Callable<T> wrap(final Callable<T> callable,
            final Map<String, String> context)
    {
        return () -> {
            if (context == null)
            {
                MDC.clear();
            }
            else
            {
                MDC.setContextMap(context);
            }
            try
            {
                return callable.call();
            }
            finally
            {
                clearTraceId();
            }
        };
    }

    /**
     * 用于父线程向线程池中提交任务时，将自身MDC中的数据复制给子线程
     *
     * @param runnable
     * @param context
     * @return
     */
    public static Runnable wrap(final Runnable runnable,
            final Map<String, String> context)
    {
        return () -> {
            if (context == null)
            {
                MDC.clear();
            }
            else
            {
                MDC.setContextMap(context);
            }
            try
            {
                runnable.run();
            }
            finally
            {
                clearTraceId();
            }
        };
    }
}
