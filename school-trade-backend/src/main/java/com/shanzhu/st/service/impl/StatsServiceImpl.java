package com.shanzhu.st.service.impl;

import com.shanzhu.st.mapper.StatsMapper;
import com.shanzhu.st.service.StatsService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @Resource
    private StatsMapper statsMapper;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> result = new HashMap<>();

        // 总用户数
        Long totalUsers = statsMapper.countTotalUsers();
        result.put("totalUsers", totalUsers);

        // 今日新增用户
        Long todayNewUsers = statsMapper.countTodayNewUsers();
        result.put("todayNewUsers", todayNewUsers);

        // 商品总数
        Long totalItems = statsMapper.countTotalItems();
        result.put("totalItems", totalItems);

        // 订单总数
        Long totalOrders = statsMapper.countTotalOrders();
        result.put("totalOrders", totalOrders);

        // 交易总额
        BigDecimal totalTransactionAmount = statsMapper.sumTotalTransactionAmount();
        result.put("totalTransactionAmount", totalTransactionAmount != null ? totalTransactionAmount : BigDecimal.ZERO);

        // 今日交易额
        BigDecimal todayTransactionAmount = statsMapper.sumTodayTransactionAmount();
        result.put("todayTransactionAmount", todayTransactionAmount != null ? todayTransactionAmount : BigDecimal.ZERO);

        return result;
    }

    @Override
    public Map<String, Object> getRecentTransactionData() {
        Map<String, Object> result = new HashMap<>();
        result.put("dailyData", statsMapper.getRecent7DaysTransactionData());
        return result;
    }

    @Override
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> result = new HashMap<>();
        result.put("categoryData", statsMapper.getCategoryStatistics());
        return result;
    }
}