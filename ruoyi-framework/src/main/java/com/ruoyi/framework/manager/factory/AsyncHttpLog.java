package com.ruoyi.framework.manager.factory;

import java.util.TimerTask;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.HttpLog;
import com.ruoyi.common.utils.StringUtils;
import cn.hutool.core.util.ArrayUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 异步打印请求日志
 * 
 * @author wind
 */
@Slf4j
public class AsyncHttpLog
{
    private static final String[] IGNORE_URLS = {"/health"};

    private static final Logger   requestLog  = LoggerFactory
            .getLogger("request-log");

    /**
     * 打印请求日志
     * @param httpLog 请求日志
     * @param result 请求结果
     * @return
     */
    public static TimerTask printLog(HttpLog httpLog, Object result)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                if (!ArrayUtil.contains(IGNORE_URLS, httpLog.getUrl()))
                {
                    httpLog.setResult(getSimplifyResult(result));
                    requestLog.info(httpLog.getLogStr());
                    // log.debug(httpLog.log());
                }
            }
        };
    }

    /**
     * 精简 data 中的 rows 最多打印10条
     * @param result 请求结果
     * @return
     */
    private static String getSimplifyResult(Object result)
    {
        String resultStr = JSON.toJSONString(result);
        if (isJsonObject(resultStr))
        {
            try
            {
                Integer successCode = 200;
                JSONObject jo = JSON.parseObject(resultStr);
                Integer code = jo.getInteger("code");
                if (successCode.equals(code)
                        && isJsonObject(jo.getString(AjaxResult.DATA_TAG)))
                {
                    // 成功 精简 data 中的 rows 最多打印10条
                    JSONObject data = jo.getJSONObject(AjaxResult.DATA_TAG);
                    if (data != null
                            && isJsonArr(data.getString(AjaxResult.ROWS_TAG)))
                    {
                        JSONArray rows = data.getJSONArray(AjaxResult.ROWS_TAG);
                        int limit = 10;
                        if (rows != null && rows.size() > limit)
                        {
                            data.put(AjaxResult.ROWS_TAG,
                                    rows.subList(0, limit));
                            resultStr = jo.toJSONString();
                        }
                    }
                }
            }
            catch (Exception e)
            {
                log.error("json 解析对象异常 解析内容为: {}", resultStr, e);
            }
        }
        return resultStr;
    }

    /**
     * 判断是否是json数组
     * @param text
     * @return
     */
    private static boolean isJsonArr(String text)
    {
        return StringUtils.startsWith(text, "[");
    }

    /**
     * 判断是否是json对象
     * @param text
     * @return
     */
    private static boolean isJsonObject(String text)
    {
        return StringUtils.startsWith(text, "{");
    }
}
