<template>
  <div class="dashboard-page" v-loading="loading">
    <el-row :gutter="16" class="mb-16">
      <el-col :xs="24" :sm="12" :lg="6" v-for="item in statCards" :key="item.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-value">{{ item.value }}</div>
          <div class="stat-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="14">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="panel-title">近 7 日订单趋势</div>
          </template>

          <el-empty v-if="orderTrend.length === 0" description="暂无趋势数据"/>

          <div v-else class="trend-list">
            <div class="trend-item" v-for="point in orderTrend" :key="point.date">
              <span class="date">{{ point.date }}</span>
              <div class="bar-wrap">
                <div class="bar" :style="{ width: `${getBarWidth(point.count)}%` }"></div>
              </div>
              <span class="count">{{ point.count }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="10">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="panel-title">运营健康摘要</div>
          </template>

          <div class="summary-row">
            <span>进行中订单</span>
            <b>{{ stats.ongoingOrders ?? 0 }}</b>
          </div>
          <div class="summary-row">
            <span>健康异常告警（7天）</span>
            <b>{{ stats.abnormalAlerts ?? 0 }}</b>
          </div>
          <div class="summary-row">
            <span>累计营收</span>
            <b>¥ {{ formatMoney(stats.totalRevenue) }}</b>
          </div>
          <div class="summary-row">
            <span>系统状态</span>
            <el-tag type="success">运行正常</el-tag>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue';
import request from '@/utils/request';

const loading = ref(false);
const stats = ref({
  userCount: 0,
  merchantCount: 0,
  orderCount: 0,
  todayNewOrders: 0,
  ongoingOrders: 0,
  abnormalAlerts: 0,
  totalRevenue: 0
});
const orderTrend = ref([]);

const statCards = computed(() => [
  {label: '平台注册用户', value: stats.value.userCount ?? 0},
  {label: '入驻商家', value: stats.value.merchantCount ?? 0},
  {label: '累计订单', value: stats.value.orderCount ?? 0},
  {label: '今日新增订单', value: stats.value.todayNewOrders ?? 0}
]);

const formatMoney = (value) => {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return '0.00';
  return Number(value).toFixed(2);
};

const normalizeTrend = (dashboardData, trendData) => {
  if (Array.isArray(dashboardData?.orderTrend7Days)) {
    return dashboardData.orderTrend7Days.map((item) => ({
      date: item.date,
      count: Number(item.count || 0)
    }));
  }

  const dates = Array.isArray(trendData?.dates) ? trendData.dates : [];
  const counts = Array.isArray(trendData?.counts) ? trendData.counts : [];
  return dates.map((d, i) => ({date: d, count: Number(counts[i] || 0)}));
};

const getBarWidth = (count) => {
  const max = Math.max(...orderTrend.value.map((x) => x.count), 1);
  return Math.max(8, (count / max) * 100);
};

const loadDashboard = async () => {
  loading.value = true;
  try {
    const [dashboardRes, globalStatsRes, trendRes] = await Promise.allSettled([
      request.get('/admin/dashboard'),
      request.get('/admin/dashboard/stats'),
      request.get('/admin/dashboard/order-trend', {params: {days: 7}})
    ]);

    const dashboardData = dashboardRes.status === 'fulfilled' ? dashboardRes.value.data : {};
    const globalStats = globalStatsRes.status === 'fulfilled' ? globalStatsRes.value.data : {};
    const trendData = trendRes.status === 'fulfilled' ? trendRes.value.data : {};

    stats.value = {
      userCount: dashboardData.userCount ?? globalStats.totalUsers ?? 0,
      merchantCount: dashboardData.merchantCount ?? globalStats.totalMerchants ?? 0,
      orderCount: dashboardData.orderCount ?? globalStats.totalOrders ?? 0,
      todayNewOrders: dashboardData.todayNewOrders ?? 0,
      ongoingOrders: globalStats.ongoingOrders ?? 0,
      abnormalAlerts: globalStats.abnormalAlerts ?? 0,
      totalRevenue: globalStats.totalRevenue ?? 0
    };

    orderTrend.value = normalizeTrend(dashboardData, trendData);
  } finally {
    loading.value = false;
  }
};

onMounted(loadDashboard);
</script>

<style scoped>
.dashboard-page {
  padding: 2px;
}

.mb-16 {
  margin-bottom: 16px;
}

.stat-card {
  border: 1px solid #e6edf6;
  border-radius: 12px;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #1d4b8f;
  line-height: 1.1;
}

.stat-label {
  margin-top: 6px;
  font-size: 13px;
  color: #6b7280;
}

.panel-card {
  border: 1px solid #e6edf6;
  border-radius: 12px;
  min-height: 320px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.trend-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.trend-item {
  display: grid;
  grid-template-columns: 90px 1fr 36px;
  align-items: center;
  gap: 10px;
}

.date {
  color: #6b7280;
  font-size: 12px;
}

.bar-wrap {
  height: 10px;
  background: #eef3fb;
  border-radius: 99px;
  overflow: hidden;
}

.bar {
  height: 100%;
  background: linear-gradient(90deg, #0ea5e9, #2563eb);
  border-radius: 99px;
}

.count {
  text-align: right;
  font-weight: 600;
  color: #1f2937;
  font-size: 13px;
}

.summary-row {
  padding: 14px 2px;
  border-bottom: 1px dashed #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #374151;
}

.summary-row:last-child {
  border-bottom: none;
}
</style>
