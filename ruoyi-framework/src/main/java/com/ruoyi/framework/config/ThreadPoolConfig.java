package com.ruoyi.framework.config;

import java.util.concurrent.*;

import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import com.ruoyi.common.utils.Threads;
import com.ruoyi.common.utils.trace.MyTaskDecorator;
import com.ruoyi.common.utils.trace.TraceIdUtil;

/**
 * 线程池配置
 *
 * @author ruoyi
 **/
@Configuration
public class ThreadPoolConfig
{
    // 核心线程池大小
    private int corePoolSize     = 50;

    // 最大可创建的线程数
    private int maxPoolSize      = 200;

    // 队列最大长度
    private int queueCapacity    = 1000;

    // 线程池维护线程所允许的空闲时间
    private int keepAliveSeconds = 300;

    /**
     * 注解@Async 默认使用线程池，执行器名称为 taskExecutor
     * @return
     */
    @Bean
    public Executor taskExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setCorePoolSize(corePoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        // 设置任务装饰器
        executor.setTaskDecorator(new MyTaskDecorator());
        // 线程池对拒绝任务(无线程可用)的处理策略
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean(name = "threadPoolTaskExecutor")
    public ThreadPoolTaskExecutor threadPoolTaskExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setMaxPoolSize(maxPoolSize);
        executor.setCorePoolSize(corePoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setTaskDecorator(new MyTaskDecorator());
        // 线程池对拒绝任务(无线程可用)的处理策略
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.CallerRunsPolicy());
        return executor;
    }

    /**
     * 执行周期性或定时任务
     */
    @Bean(name = "scheduledExecutorService")
    protected ScheduledExecutorService scheduledExecutorService()
    {
        return new ScheduledThreadPoolExecutor(corePoolSize,
                BasicThreadFactory.builder().namingPattern("schedule-pool-%d")
                        .daemon(true).build(),
                new ThreadPoolExecutor.CallerRunsPolicy())
        {
            @Override
            public ScheduledFuture<?> schedule(Runnable command, long delay,
                    TimeUnit unit)
            {
                return super.schedule(
                        TraceIdUtil.wrap(command, MDC.getCopyOfContextMap()),
                        delay, unit);
            }

            @Override
            protected void afterExecute(Runnable r, Throwable t)
            {
                super.afterExecute(
                        TraceIdUtil.wrap(r, MDC.getCopyOfContextMap()), t);
                Threads.printException(r, t);
            }
        };
    }
}
