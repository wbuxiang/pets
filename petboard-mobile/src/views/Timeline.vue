<template>
  <div class="timeline-page">
    <van-nav-bar title="寄养动态" left-arrow @click-left="$router.back()"/>

    <div class="video-monitor-section">
      <div class="video-placeholder">
        <van-icon name="video-o" size="40"/>
        <p v-if="orderId">订单 {{ orderNo || `#${orderId}` }} 监控占位（可接入 IoT 视频流）</p>
        <p v-else>未指定订单，当前展示演示动态</p>
      </div>
    </div>

    <van-steps direction="vertical" :active="0" class="timeline-steps">
      <van-step v-for="log in logs" :key="log.id">
        <div class="timeline-header">
          <h3>{{ log.actionType }}</h3>
          <span class="time">{{ log.createTime }}</span>
        </div>
        <p class="desc">{{ log.description }}</p>

        <div class="media-grid" v-if="log.images && log.images.length > 0">
          <van-image v-for="(img, idx) in log.images" :key="idx" width="80" height="80" :src="img" radius="4"/>
        </div>

        <van-tag type="danger" v-if="log.isAbnormal" class="mt-2">健康指标异常上报</van-tag>
      </van-step>
    </van-steps>
  </div>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {useRoute} from 'vue-router';
import {getTimelineLogs} from '@/api/order';

const route = useRoute();
const orderId = route.query.orderId;
const orderNo = route.query.orderNo;

const logs = ref([]);

const parseImages = (images) => {
  if (!images) return [];
  if (Array.isArray(images)) return images;
  return String(images)
      .split(',')
      .map((x) => x.trim())
      .filter(Boolean);
};

const demoLogs = () => [
  {
    id: 3,
    actionType: '健康检测打卡',
    createTime: '今天 14:30',
    description: '体温正常，精神状态良好，排便正常。',
    images: [],
    isAbnormal: false
  },
  {
    id: 2,
    actionType: '午餐喂养',
    createTime: '今天 12:00',
    description: '按喂养计划完成进食，食量良好。',
    images: ['https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg'],
    isAbnormal: false
  },
  {
    id: 1,
    actionType: '办理入住',
    createTime: '今天 10:00',
    description: '宠物已安全抵达商家并完成入住。',
    images: [],
    isAbnormal: false
  }
];

const loadLogs = async () => {
  if (!orderId) {
    logs.value = demoLogs();
    return;
  }

  try {
    const res = await getTimelineLogs(orderId);
    const list = Array.isArray(res.data) ? res.data : [];
    logs.value = list.map((item, idx) => ({
      id: item.id || `${item.type}-${idx}`,
      actionType: item.title || '服务记录',
      createTime: item.time ? String(item.time).replace('T', ' ').slice(0, 16) : '-',
      description: item.description || item.remark || '-',
      images: parseImages(item.images),
      isAbnormal: !!item.isAbnormal
    }));

    if (logs.value.length === 0) {
      logs.value = demoLogs();
    }
  } catch {
    logs.value = demoLogs();
  }
};

onMounted(loadLogs);
</script>

<style scoped>
.timeline-page {
  background: #f7f8fa;
  min-height: 100vh;
}

.video-monitor-section {
  padding: 15px;
  background: #fff;
  margin-bottom: 10px;
}

.video-placeholder {
  height: 180px;
  background: #1a1a1a;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  text-align: center;
  padding: 0 12px;
}

.timeline-steps {
  background: #fff;
  padding: 10px 20px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.timeline-header h3 {
  margin: 0;
  font-size: 16px;
  color: #323233;
}

.time {
  font-size: 12px;
  color: #969799;
}

.desc {
  font-size: 14px;
  color: #666;
  margin: 0 0 10px 0;
}

.media-grid {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.mt-2 {
  margin-top: 8px;
}
</style>
