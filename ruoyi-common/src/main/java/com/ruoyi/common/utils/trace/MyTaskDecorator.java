package com.ruoyi.common.utils.trace;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

/**
 * 线程池修饰类
 *
 * @author wind
 */
@Component
@Slf4j
public class MyTaskDecorator implements TaskDecorator
{
    @Override
    public Runnable decorate(Runnable runnable)
    {
        // 获取主线程中的请求信息
        String traceId = MDC.get(TraceIdUtil.TRACE_ID);
        // Map<String, String> copyOfContextMap = MDC.getCopyOfContextMap();
        // log.info("copyOfContextMap:{}", copyOfContextMap);
        return () -> {
            try
            {
                // 将主线程的请求信息，设置到子线程中
                TraceIdUtil.setTraceId(traceId);
                // 执行子线程，这一步不要忘了
                runnable.run();
            }
            finally
            {
                // 线程结束，清空这些信息，否则可能造成内存泄漏
                MDC.clear();
            }
        };
    }
}
