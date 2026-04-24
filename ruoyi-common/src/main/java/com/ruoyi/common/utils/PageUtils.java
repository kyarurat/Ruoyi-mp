package com.ruoyi.common.utils;

import java.util.ArrayList;
import java.util.List;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.sql.SqlUtil;

/**
 * 分页工具类
 * 
 * @author ruoyi
 */
public class PageUtils extends PageHelper
{
    /**
     * 设置请求分页数据
     */
    public static void startPage()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
        Boolean reasonable = pageDomain.getReasonable();
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);
    }

    /**
     * 清理分页的线程变量
     */
    public static void clearPage()
    {
        PageHelper.clearPage();
    }

    /**
     * 构建 MyBatis-Plus 分页对象
     */
    public static <T> Page<T> buildPage()
    {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        long pageNum = normalizePageNum(pageDomain.getPageNum(), pageDomain.getReasonable());
        long pageSize = normalizePageSize(pageDomain.getPageSize(), pageDomain.getReasonable());
        Page<T> page = new Page<>(pageNum, pageSize);
        page.setOrders(buildOrderItems(pageDomain));
        return page;
    }

    private static long normalizePageNum(Integer pageNum, Boolean reasonable)
    {
        if (pageNum == null)
        {
            return 1L;
        }
        return Boolean.TRUE.equals(reasonable) && pageNum < 1 ? 1L : pageNum.longValue();
    }

    private static long normalizePageSize(Integer pageSize, Boolean reasonable)
    {
        if (pageSize == null)
        {
            return 10L;
        }
        return Boolean.TRUE.equals(reasonable) && pageSize < 1 ? 10L : pageSize.longValue();
    }

    private static List<OrderItem> buildOrderItems(PageDomain pageDomain)
    {
        String orderByColumn = pageDomain.getOrderByColumn();
        if (StringUtils.isEmpty(orderByColumn))
        {
            return new ArrayList<>();
        }

        String[] columns = StringUtils.split(orderByColumn, ",");
        List<OrderItem> orders = new ArrayList<>(columns.length);
        for (String column : columns)
        {
            if (StringUtils.isEmpty(column))
            {
                continue;
            }
            String orderColumn = SqlUtil.escapeOrderBySql(StringUtils.toUnderScoreCase(column.trim()));
            if ("desc".equalsIgnoreCase(pageDomain.getIsAsc()))
            {
                orders.add(OrderItem.desc(orderColumn));
            }
            else
            {
                orders.add(OrderItem.asc(orderColumn));
            }
        }
        return orders;
    }
}
