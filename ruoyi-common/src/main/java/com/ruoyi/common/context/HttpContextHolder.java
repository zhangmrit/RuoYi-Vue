package com.ruoyi.common.context;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.HttpLog;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import cn.hutool.core.util.IdUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * http请求holder
 * @author wind
 */
public class HttpContextHolder
{
    /**
     * 支持父子线程之间的数据传递
     */
    private static final ThreadLocal<HttpLog> CONTEXT = new TransmittableThreadLocal<>();

    public static void setHttpLog(HttpLog httpLog)
    {
        CONTEXT.set(httpLog);
    }

    public static HttpLog getHttpLog()
    {
        return CONTEXT.get();
    }

    public static String getUUID()
    {
        HttpLog httpLog = getHttpLog();
        return httpLog != null ? CONTEXT.get().getUuid() : null;
    }

    /**
     * 清楚上下文数据，否则可能造成线程之间混乱
     */
    public static void clear()
    {
        CONTEXT.remove();
    }

    public static void setHttpLog(HttpServletRequest request)
    {
        String ip = IpUtils.getIpAddr(request);
        HttpLog httpLog = new HttpLog();
        Map<String, String> headers = getRequestHeaders(request);
        httpLog.setHeaders(headers);
        httpLog.setVersion(headers.get(Constants.X_VERSION));
        httpLog.setDeviceId(headers.get(Constants.X_DEVICE_ID));
        httpLog.setStartTime(System.currentTimeMillis());
        httpLog.setUuid(IdUtil.fastSimpleUUID()).setIp(ip);
        httpLog.setUrl(request.getRequestURI()).setMethod(request.getMethod());
        setHttpLog(httpLog);
        Object user = SecurityUtils.getAuthentication().getPrincipal();
        if (!Constants.ANONYMOUS_USER.equals(user))
        {
            SysUser sysUser = SecurityUtils.getLoginUser().getUser();
            httpLog.setUserId(sysUser.getUserId());
            httpLog.setNickName(sysUser.getNickName());
        }
    }

    private static Map<String, String> getRequestHeaders(
            HttpServletRequest request)
    {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements())
        {
            String headerName = headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }
}