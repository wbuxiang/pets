<template>
  <div class="order-page">
    <van-nav-bar title="我的订单"/>
    <van-tabs v-model:active="activeTab">
      <van-tab title="全部" name="all"></van-tab>
      <van-tab title="待接单" name="0"></van-tab>
      <van-tab title="进行中" name="2"></van-tab>
      <van-tab title="已完成" name="3"></van-tab>
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
      >
        <van-card
            v-for="item in orderList"
            :key="item.id"
            :price="item.totalPrice"
            :title="item.orderNo"
            :desc="getStatusText(item.status)"
        >
          <template #tags>
            <van-tag type="primary">{{ getStatusText(item.status) }}</van-tag>
          </template>
        </van-card>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import {ref} from 'vue';
import {listMyOrders} from '@/api/order';

const orderList = ref([]);
const activeTab = ref('all');
const loading = ref(false);
const finished = ref(false);
const refreshing = ref(false);
const pageNum = ref(1);

const onLoad = async () => {
  try {
    const params = {pageNum: pageNum.value, pageSize: 10};
    if (activeTab.value !== 'all') {
      params.status = activeTab.value;
    }
    const res = await listMyOrders(params);
    orderList.value = [...orderList.value, ...res.data.records];
    loading.value = false;
    if (res.data.pages <= pageNum.value) {
      finished.value = true;
    } else {
      pageNum.value++;
    }
  } catch (err) {
    loading.value = false;
    finished.value = true;
  }
};

const onRefresh = async () => {
  pageNum.value = 1;
  finished.value = false;
  orderList.value = [];
  await onLoad();
  refreshing.value = false;
};

const getStatusText = (status) => {
  const statusMap = {
    0: '待接单',
    1: '已接单',
    2: '进行中',
    3: '已完成',
    4: '已取消'
  };
  return statusMap[status] || '未知';
};
</script>

<style scoped>
.order-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 50px;
}
</style>
