<template>
  <div class="order-page">
    <van-nav-bar title="我的订单" fixed placeholder/>

    <van-tabs v-model:active="activeTab" sticky offset-top="46" @change="onTabChange">
      <van-tab title="全部" name="all"/>
      <van-tab title="待接单" name="0"/>
      <van-tab title="进行中" name="2"/>
      <van-tab title="已完成" name="3"/>
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="onLoad">
        <van-empty v-if="orderList.length === 0 && !loading" description="暂无订单"/>

        <van-card
            v-for="item in orderList"
            :key="item.id"
            :price="Number(item.totalPrice || 0)"
            :title="`寄养订单 ${item.orderNo || `#${item.id}`}`"
            :desc="`${formatTime(item.startTime)} 至 ${formatTime(item.endTime)}`"
        >
          <template #tags>
            <van-tag :type="getStatusType(item.status)" size="medium">{{ getStatusText(item.status) }}</van-tag>
          </template>

          <template #footer>
            <van-button size="small" v-if="item.status === 0" @click="handleCancel(item.id)">取消订单</van-button>
            <van-button size="small" type="primary" v-if="item.status === 0" @click="handlePay(item.id)">立即支付
            </van-button>
            <van-button size="small" type="success" v-if="[1, 2, 3].includes(item.status)" @click="goTimeline(item)">
              查看动态
            </van-button>
            <van-button size="small" type="warning" v-if="item.status === 2" @click="handleComplete(item.id)">确认完成
            </van-button>
          </template>
        </van-card>
      </van-list>
    </van-pull-refresh>

    <mobile-tabbar/>
  </div>
</template>

<script setup>
import {ref} from 'vue';
import {cancelOrder, completeOrder, listMyOrders} from '@/api/order';
import {createPayment} from '@/api/payment';
import {showConfirmDialog, showToast} from 'vant';
import MobileTabbar from '@/components/MobileTabbar.vue';
import {useRouter} from 'vue-router';

const router = useRouter();
const orderList = ref([]);
const activeTab = ref('all');
const loading = ref(false);
const finished = ref(false);
const refreshing = ref(false);
const pageNum = ref(1);
const pageSize = 10;

const formatTime = (time) => {
  if (!time) return '-';
  return String(time).replace('T', ' ').slice(0, 16);
};

const onLoad = async () => {
  try {
    const params = {current: pageNum.value, size: pageSize};
    if (activeTab.value !== 'all') params.status = Number(activeTab.value);

    const res = await listMyOrders(params);
    const page = res.data || {};
    const records = Array.isArray(page.records) ? page.records : [];
    orderList.value = [...orderList.value, ...records];

    const pages = Number(page.pages || 1);
    if (pageNum.value >= pages || records.length === 0) {
      finished.value = true;
    } else {
      pageNum.value += 1;
    }
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const onRefresh = async () => {
  pageNum.value = 1;
  finished.value = false;
  orderList.value = [];
  await onLoad();
};

const onTabChange = () => {
  onRefresh();
};

const handleCancel = (id) => {
  showConfirmDialog({title: '取消订单', message: '确定要取消该寄养订单吗？'})
      .then(async () => {
        await cancelOrder(id);
        showToast('订单已取消');
        onRefresh();
      })
      .catch(() => {
      });
};

const handlePay = async (orderId) => {
  const res = await createPayment(orderId);
  const paymentNo = res.data?.paymentNo || res.data?.tradeNo || '';
  showToast(paymentNo ? `已创建支付单：${paymentNo}` : '支付单已创建');
};

const handleComplete = async (orderId) => {
  await completeOrder(orderId);
  showToast('订单已完成');
  onRefresh();
};

const goTimeline = (order) => {
  router.push({path: '/timeline', query: {orderId: order.id, orderNo: order.orderNo}});
};

const getStatusText = (status) => {
  const map = {
    0: '待接单',
    1: '已接单',
    2: '寄养进行中',
    3: '已完成',
    4: '已取消'
  };
  return map[status] || '未知';
};

const getStatusType = (status) => {
  const map = {
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'default',
    4: 'danger'
  };
  return map[status] || 'default';
};
</script>

<style scoped>
.order-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 56px;
}

.van-card {
  margin-top: 10px;
  background: #fff;
}
</style>
