package com.ruoyi.common.core.domain;

import java.util.Map;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author wind
 * @since 2022-05-12 17:35
 */
@Data
@Accessors(chain = true)
public class HttpLog
{
    private String              uuid;

    private String              url;

    private String              method;

    private String              className;

    private String              ip;

    private String              params;

    private long                startTime;

    private long                endTime;

    private long                userId;

    private String              nickName;

    private Map<String, String> headers;

    private String              result;

    private String              version;

    private String              deviceId;

    public long getCostTime()
    {
        return endTime - startTime;
    }

    public String getLogStr()
    {
        String urlAndMethod = url + " " + method;
        StringBuilder sb = new StringBuilder("\n");
        sb.append("------------- 开始 -------------").append("\n");
        sb.append("请求地址: ").append(urlAndMethod).append("\n");
        sb.append("类名方法: ").append(className).append("\n");
        sb.append("远程地址: ").append(ip).append("\n");
        sb.append("用户编号: ").append(userId).append("\n");
        sb.append("设备编号: ").append(deviceId).append("\n");
        sb.append("请求头部: ").append(headers).append("\n");
        sb.append("请求参数: ").append(params).append("\n");
        sb.append("响应结果: ").append(result).append("\n");
        sb.append("请求耗时: ").append(getCostTime()).append(" ms\n");
        sb.append("------------- 结束 -------------");
        return sb.toString();
    }

    public String log()
    {
        return new ToStringBuilder(this, ToStringStyle.NO_CLASS_NAME_STYLE)
                .append("url", url).append("method", method)
                .append("className", className).append("headers", headers)
                .append("ip", ip).append("userId", userId)
                .append("deviceId", deviceId).append("startTime", startTime)
                .append("endTime", endTime)
                .append("cost", getCostTime() + " ms").append("params", params)
                .append("result", result).toString();
    }
}
