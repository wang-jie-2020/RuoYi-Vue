package com.ruoyi.framework.config;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Field;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;

/**
 * 自定义 XML insert 的雪花ID自动填充：
 * 实体 @TableId 为 ASSIGN_ID 且主键为 null 时，在 SQL 执行前写入 ID。
 * MyBatis-Plus 内置 insert 由主键生成器处理，这里跳过（值已非 null）。
 */
@Component
@Intercepts(@Signature(type = Executor.class, method = "update", args = { MappedStatement.class, Object.class }))
public class SnowflakeIdInterceptor implements Interceptor
{
    private static final ConcurrentHashMap<Class<?>, Optional<Field>> ID_FIELDS = new ConcurrentHashMap<>();

    @Override
    public Object intercept(Invocation invocation) throws Throwable
    {
        MappedStatement ms = (MappedStatement) invocation.getArgs()[0];
        if (ms.getSqlCommandType() == SqlCommandType.INSERT)
        {
            fill(invocation.getArgs()[1]);
        }
        return invocation.proceed();
    }

    private void fill(Object param)
    {
        if (param == null)
        {
            return;
        }
        if (param instanceof Map)
        {
            ((Map<?, ?>) param).values().forEach(this::fill);
        }
        else if (param instanceof Collection)
        {
            ((Collection<?>) param).forEach(this::fill);
        }
        else if (!param.getClass().getName().startsWith("java."))
        {
            fillOne(param);
        }
    }

    private void fillOne(Object entity)
    {
        Optional<Field> idField = ID_FIELDS.computeIfAbsent(entity.getClass(), c ->
        {
            for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass())
            {
                for (Field f : k.getDeclaredFields())
                {
                    TableId ann = f.getAnnotation(TableId.class);
                    if (ann != null && ann.type() == IdType.ASSIGN_ID && (f.getType() == Long.class || f.getType() == long.class))
                    {
                        f.setAccessible(true);
                        return Optional.of(f);
                    }
                }
            }
            return Optional.empty();
        });
        if (!idField.isPresent())
        {
            return;
        }
        try
        {
            Field f = idField.get();
            if (f.get(entity) == null || Long.valueOf(0L).equals(f.get(entity)))
            {
                f.set(entity, IdWorker.getId());
            }
        }
        catch (IllegalAccessException e)
        {
            throw new IllegalStateException("雪花ID填充失败: " + entity.getClass(), e);
        }
    }
}
