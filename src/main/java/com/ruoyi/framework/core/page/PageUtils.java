package com.ruoyi.framework.core.page;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * MyBatis-Plus 分页辅助
 */
public class PageUtils
{
    /** 不分页：用于导出等需要全量数据的场景 */
    public static <T> Page<T> allPage()
    {
        Page<T> page = new Page<>(1, Long.MAX_VALUE);
        page.setSearchCount(false);
        return page;
    }
}
