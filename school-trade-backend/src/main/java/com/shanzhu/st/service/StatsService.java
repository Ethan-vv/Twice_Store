// StatsService.java
package com.shanzhu.st.service;

import java.math.BigDecimal;
import java.util.Map;

public interface StatsService {
    // 获取仪表盘关键数据
    Map<String, Object> getDashboardStats();

    // 获取最近7天交易数据
    Map<String, Object> getRecentTransactionData();

    // 获取商品分类统计
    Map<String, Object> getCategoryStats();
}