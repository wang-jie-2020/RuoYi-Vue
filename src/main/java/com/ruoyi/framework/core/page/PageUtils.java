package com.ruoyi.framework.core.page;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.framework.utils.StringUtils;
import com.ruoyi.framework.utils.sql.SqlUtil;

/**
 * MyBatis-Plus 分页辅助
 */
public class PageUtils
{
    /** 从当前请求参数构建分页对象（pageNum/pageSize/orderByColumn/isAsc） */
    public static <T> Page<T> getPage()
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

    /** 不分页：用于导出等需要全量数据的场景 */
    public static <T> Page<T> allPage()
    {
        Page<T> page = new Page<>(1, Long.MAX_VALUE);
        page.setSearchCount(false);
        return page;
    }
}
