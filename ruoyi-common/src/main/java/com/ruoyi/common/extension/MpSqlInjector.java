package com.ruoyi.common.extension;

import java.util.List;

import org.apache.ibatis.session.Configuration;
import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.injector.DefaultSqlInjector;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.extension.injector.methods.InsertBatchSomeColumn;

/**
 * 扩展默认的数据方法
 **/
public class MpSqlInjector extends DefaultSqlInjector
{
    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration,
            Class<?> mapperClass, TableInfo tableInfo)
    {
        List<AbstractMethod> methodList = super.getMethodList(configuration,
                mapperClass, tableInfo);
        methodList.add(new InsertBatchSomeColumn());
        return methodList;
    }
}