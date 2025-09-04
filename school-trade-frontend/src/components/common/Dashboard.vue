<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <!-- 数据卡片 -->
      <el-col :xs="12" :sm="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card">
          <div class="stat-icon" :style="{ color: stat.color }">
            <i :class="stat.icon"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-title">{{ stat.title }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 交易趋势图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>近7天交易趋势</span>
          </template>
          <div ref="transactionChart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 商品分类图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>商品分类分布</span>
          </template>
          <div ref="categoryChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts';

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: [
        { title: '总用户数', value: 0, icon: 'el-icon-user', color: '#409EFF' },
        { title: '今日新增', value: 0, icon: 'el-icon-user-solid', color: '#67C23A' },
        { title: '商品总数', value: 0, icon: 'el-icon-goods', color: '#E6A23C' },
        { title: '订单总数', value: 0, icon: 'el-icon-document', color: '#F56C6C' },
        { title: '交易总额', value: '￥0', icon: 'el-icon-money', color: '#909399' },
        { title: '今日交易额', value: '￥0', icon: 'el-icon-coin', color: '#FF9900' }
      ],
      transactionChart: null,
      categoryChart: null
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.initCharts();
      this.loadDashboardData();
    });
    
    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    if (this.transactionChart) {
      this.transactionChart.dispose();
    }
    if (this.categoryChart) {
      this.categoryChart.dispose();
    }
    window.removeEventListener('resize', this.handleResize);
  },
  methods: {
    initCharts() {
      // 初始化交易趋势图
      this.transactionChart = echarts.init(this.$refs.transactionChart);
      this.transactionChart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: ['订单数', '交易金额']
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: []
        },
        yAxis: [
          {
            type: 'value',
            name: '订单数',
            position: 'left'
          },
          {
            type: 'value',
            name: '金额(元)',
            position: 'right'
          }
        ],
        series: [
          {
            name: '订单数',
            type: 'line',
            smooth: true,
            data: [],
            itemStyle: {
              color: '#5470C6'
            }
          },
          {
            name: '交易金额',
            type: 'line',
            smooth: true,
            yAxisIndex: 1,
            data: [],
            itemStyle: {
              color: '#91CC75'
            }
          }
        ]
      });

      // 初始化分类饼图
      this.categoryChart = echarts.init(this.$refs.categoryChart);
      this.categoryChart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: 10,
          top: 'center',
          data: []
        },
        series: [
          {
            name: '商品分类',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{b}: {c}'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '14',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: true
            },
            data: []
          }
        ]
      });
    },

    handleResize() {
      if (this.transactionChart) {
        this.transactionChart.resize();
      }
      if (this.categoryChart) {
        this.categoryChart.resize();
      }
    },

    async loadDashboardData() {
      try {
        console.log('开始加载仪表板数据...');
        
        // 加载基础统计数据
        const statsResponse = await this.$http.get('/stats/dashboard');
        console.log('仪表板数据响应:', statsResponse.data);
        
        // 注意：数据在 response.data.data 中
        const statsData = statsResponse.data.data || {};
        
        this.stats[0].value = statsData.totalUsers || 0;
        this.stats[1].value = statsData.todayNewUsers || 0;
        this.stats[2].value = statsData.totalItems || 0;
        this.stats[3].value = statsData.totalOrders || 0;
        this.stats[4].value = `￥${(statsData.totalTransactionAmount || 0).toFixed(2)}`;
        this.stats[5].value = `￥${(statsData.todayTransactionAmount || 0).toFixed(2)}`;

        // 加载交易趋势数据
        const transactionResponse = await this.$http.get('/stats/recent-transactions');
        console.log('交易数据响应:', transactionResponse.data);
        const transactionData = transactionResponse.data.data || {};
        const dailyData = transactionData.dailyData || [];

        // 加载分类数据
        const categoryResponse = await this.$http.get('/stats/category-stats');
        console.log('分类数据响应:', categoryResponse.data);
        const categoryData = categoryResponse.data.data || {};
        const categoryList = categoryData.categoryData || [];

        // 更新图表
        this.$nextTick(() => {
          this.updateTransactionChart(dailyData);
          this.updateCategoryChart(categoryList);
        });

      } catch (error) {
        console.error('加载数据失败:', error);
        if (error.response) {
          console.error('错误状态码:', error.response.status);
          console.error('错误数据:', error.response.data);
        }
        this.$message.error('加载数据失败');
      }
    },

    updateTransactionChart(dailyData) {
      console.log('交易图表数据:', dailyData);
      
      const dates = [];
      const orderCounts = [];
      const amounts = [];

      dailyData.forEach(item => {
        dates.push(item.date);
        orderCounts.push(item.orderCount || 0);
        amounts.push(item.totalAmount || 0);
      });

      console.log('处理后的数据 - 日期:', dates);
      console.log('处理后的数据 - 订单数:', orderCounts);
      console.log('处理后的数据 - 金额:', amounts);

      this.transactionChart.setOption({
        xAxis: {
          data: dates
        },
        series: [
          {
            data: orderCounts
          },
          {
            data: amounts
          }
        ]
      });
    },

    updateCategoryChart(categoryData) {
      console.log('分类图表数据:', categoryData);
      
      const legendData = [];
      const seriesData = [];

      categoryData.forEach(item => {
        legendData.push(item.categoryName || '未知');
        seriesData.push({
          value: item.itemCount || 0,
          name: item.categoryName || '未知'
        });
      });

      console.log('处理后的数据 - 图例:', legendData);
      console.log('处理后的数据 - 系列:', seriesData);

      this.categoryChart.setOption({
        legend: {
          data: legendData
        },
        series: [
          {
            data: seriesData
          }
        ]
      });
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
  position: relative;
}

.stat-card ::v-deep .el-card__body {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  font-size: 40px;
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-title {
  color: #909399;
  font-size: 14px;
}
</style>