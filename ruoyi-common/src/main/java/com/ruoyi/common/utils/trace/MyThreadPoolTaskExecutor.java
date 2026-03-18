package com.ruoyi.common.utils.trace;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import org.slf4j.MDC;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 自定义线程池
 *
 * @author wind
 */
public final class MyThreadPoolTaskExecutor extends ThreadPoolTaskExecutor
{
    private static final long serialVersionUID = 749012586218328775L;

    public MyThreadPoolTaskExecutor()
    {
        super();
    }

    @Override
    public void execute(Runnable task)
    {
        super.execute(TraceIdUtil.wrap(task, MDC.getCopyOfContextMap()));
    }

    @Override
    public <T> Future<T> submit(Callable<T> task)
    {
        return super.submit(TraceIdUtil.wrap(task, MDC.getCopyOfContextMap()));
    }

    @Override
    public Future<?> submit(Runnable task)
    {
        return super.submit(TraceIdUtil.wrap(task, MDC.getCopyOfContextMap()));
    }
}