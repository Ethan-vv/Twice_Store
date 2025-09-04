package com.shanzhu.st.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {
    Long countTotalUsers();
    Long countTodayNewUsers();
    Long countTotalItems();
    Long countTotalOrders();
    BigDecimal sumTotalTransactionAmount();
    BigDecimal sumTodayTransactionAmount();
    List<Map<String, Object>> getRecent7DaysTransactionData();
    List<Map<String, Object>> getCategoryStatistics();
}