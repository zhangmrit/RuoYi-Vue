package com.ruoyi.common.context;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import com.ruoyi.common.utils.trace.TraceIdUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * http上下文过滤器
 * @author wind
 */
@Configuration
public class HttpContextFilter extends OncePerRequestFilter
{
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain filterChain)
            throws IOException, ServletException
    {
        try
        {
            HttpContextHolder.setHttpLog(request);
            TraceIdUtil.setTraceId(HttpContextHolder.getUUID());
            // TraceIdUtil.setTraceIdIfAbsent();
            filterChain.doFilter(request, response);
        }
        finally
        {
            TraceIdUtil.removeTraceId();
        }
    }
}