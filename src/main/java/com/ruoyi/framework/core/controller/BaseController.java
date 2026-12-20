package com.ruoyi.framework.core.controller;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.framework.constant.HttpStatus;
import com.ruoyi.framework.core.domain.R;
import com.ruoyi.framework.core.domain.model.LoginUser;
import com.ruoyi.framework.core.page.PageDomain;
import com.ruoyi.framework.core.page.TableDataInfo;
import com.ruoyi.framework.core.page.TableSupport;
import com.ruoyi.framework.utils.DateUtils;
import com.ruoyi.framework.utils.SecurityUtils;
import com.ruoyi.framework.utils.StringUtils;
import com.ruoyi.framework.utils.sql.SqlUtil;

/**
 * web层通用数据处理
 * 
 * @author ruoyi
 */
public class BaseController
{
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 将前台传递过来的日期格式的字符串，自动转化为Date类型
     */
    @InitBinder
    public void initBinder(WebDataBinder binder)
    {
        // Date 类型转换
        binder.registerCustomEditor(Date.class, new PropertyEditorSupport()
        {
            @Override
            public void setAsText(String text)
            {
                setValue(DateUtils.parseDate(text));
            }
        });
    }

    /**
     * 构建 MyBatis-Plus 分页对象（含排序）
     */
    protected <T> Page<T> getPage()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Page<T> page = new Page<>(pageDomain.getPageNum(), pageDomain.getPageSize());
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        if (StringUtils.isNotEmpty(orderBy))
        {
            String[] parts = StringUtils.split(orderBy, " ");
            OrderItem item = new OrderItem();
            item.setColumn(parts[0]);
            item.setAsc(parts.length < 2 || "asc".equalsIgnoreCase(parts[1]));
            page.addOrder(item);
        }
        return page;
    }

    /**
     * 响应请求分页数据
     */
    protected <T> TableDataInfo<T> getDataTable(IPage<T> page)
    {
        TableDataInfo<T> rspData = new TableDataInfo<>();
        rspData.setCode(HttpStatus.SUCCESS);
        rspData.setMsg("查询成功");
        rspData.setRows(page.getRecords());
        rspData.setTotal(page.getTotal());
        return rspData;
    }

    /**
     * 返回成功
     */
    public <T> R<T> success()
    {
        return R.ok();
    }

    /**
     * 返回失败消息
     */
    public <T> R<T> error()
    {
        return R.fail();
    }

    /**
     * 返回成功消息
     */
    public <T> R<T> success(String message)
    {
        return R.ok(null, message);
    }

    /**
     * 返回成功数据
     */
    public <T> R<T> success(T data)
    {
        return R.ok(data);
    }

    /**
     * 返回失败消息
     */
    public <T> R<T> error(String message)
    {
        return R.fail(message);
    }

    /**
     * 返回警告消息
     */
    public <T> R<T> warn(String message)
    {
        return R.warn(message);
    }

    /**
     * 响应返回结果
     * 
     * @param rows 影响行数
     * @return 操作结果
     */
    protected <T> R<T> toAjax(int rows)
    {
        return rows > 0 ? R.ok() : R.fail();
    }

    /**
     * 响应返回结果
     * 
     * @param result 结果
     * @return 操作结果
     */
    protected <T> R<T> toAjax(boolean result)
    {
        return result ? R.ok() : R.fail();
    }


    /**
     * 获取用户缓存信息
     */
    public LoginUser getLoginUser()
    {
        return SecurityUtils.getLoginUser();
    }

    /**
     * 获取登录用户id
     */
    public Long getUserId()
    {
        return getLoginUser().getUserId();
    }


    /**
     * 获取登录用户名
     */
    public String getUsername()
    {
        return getLoginUser().getUsername();
    }
}
