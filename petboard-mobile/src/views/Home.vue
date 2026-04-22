<template>
  <div class="page">
    <van-sticky>
      <div class="header">
        <div class="loc" @click="refreshNearby">
          <van-icon name="location-o"/>
          <span>{{ locationLabel }}</span>
        </div>
        <van-search v-model="keyword" shape="round" placeholder="搜索商家/服务"/>
      </div>
    </van-sticky>

    <div class="hero">
      <h2>智能宠物寄养服务</h2>
      <p>LBS 推荐 + 透明打卡 + 在线签约支付</p>
    </div>

    <van-grid :column-num="4" :border="false" class="quick-grid">
      <van-grid-item icon="search" text="附近商家" @click="scrollToList"/>
      <van-grid-item icon="calendar-o" text="智能预约" @click="goBooking()"/>
      <van-grid-item icon="clock-o" text="服务动态" to="/timeline"/>
      <van-grid-item icon="friends-o" text="宠物档案" to="/my"/>
    </van-grid>

    <van-cell title="附近推荐" value="按距离排序"/>

    <div ref="listRef">
      <van-pull-refresh v-model="refreshing" @refresh="refreshNearby">
        <van-empty v-if="displayList.length === 0 && !loading" description="暂无商家"/>

        <van-card
            v-for="item in displayList"
            :key="item.id"
            :title="item.shopName"
            :desc="item.desc"
            :thumb="item.cover"
            :price="item.price"
            currency="¥"
            class="merchant-card"
        >
          <template #tags>
            <van-tag plain type="primary">{{ item.city || '同城' }}</van-tag>
            <van-tag plain type="success" style="margin-left: 6px">评分 {{ item.rating }}</van-tag>
          </template>
          <template #footer>
            <van-button size="small" @click="goBoard(item)">发布需求</van-button>
            <van-button size="small" type="primary" @click="goBooking(item)">立即预约</van-button>
          </template>
        </van-card>
      </van-pull-refresh>
    </div>

    <mobile-tabbar/>
  </div>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue';
import {useRouter} from 'vue-router';
import {showToast} from 'vant';
import {searchNearbyMerchants} from '@/api/location';
import MobileTabbar from '@/components/MobileTabbar.vue';

const router = useRouter();
const keyword = ref('');
const loading = ref(false);
const refreshing = ref(false);
const merchants = ref([]);
const listRef = ref(null);

const locationLabel = ref('杭州西湖区');
const lat = ref(30.2741);
const lng = ref(120.1551);

const normalizeMerchant = (m, index) => ({
  id: m.id ?? m.merchantId ?? index + 1,
  shopName: m.shopName ?? m.name ?? '宠物寄养门店',
  city: m.city ?? '本地',
  rating: Number(m.rating ?? 4.8).toFixed(1),
  distance: Number(m.distance ?? 0).toFixed(1),
  price: Number(m.price ?? m.minPrice ?? 88),
  cover: 'https://fastly.jsdelivr.net/npm/@vant/assets/cat.jpeg',
  desc: `${m.address ?? '环境整洁，支持实时打卡'} · 距离 ${Number(m.distance ?? 0).toFixed(1)}km`
});

const displayList = computed(() => {
  const key = keyword.value.trim().toLowerCase();
  if (!key) return merchants.value;
  return merchants.value.filter((m) => m.shopName.toLowerCase().includes(key) || (m.desc || '').toLowerCase().includes(key));
});

const refreshNearby = async () => {
  loading.value = true;
  try {
    const res = await searchNearbyMerchants({
      latitude: lat.value,
      longitude: lng.value,
      radius: 15
    });

    const rawList = Array.isArray(res.data) ? res.data : [];
    merchants.value = rawList.map(normalizeMerchant);

    if (!merchants.value.length) {
      merchants.value = [
        normalizeMerchant({id: 1, shopName: '萌宠乐园寄养中心', city: '杭州', rating: 4.9, distance: 1.2, price: 98}),
        normalizeMerchant({id: 2, shopName: '安心宠物之家', city: '杭州', rating: 4.7, distance: 3.1, price: 88})
      ];
    }
  } catch {
    merchants.value = [normalizeMerchant({
      id: 1,
      shopName: '萌宠乐园寄养中心',
      city: '杭州',
      rating: 4.9,
      distance: 1.2,
      price: 98
    })];
    showToast('获取附近商家失败，已展示演示数据');
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const goBooking = (merchant) => {
  const target = merchant || merchants.value[0];
  const query = target?.id ? {merchantId: target.id, merchantName: target.shopName} : {};
  router.push({path: '/booking', query});
};

const goBoard = (merchant) => {
  const target = merchant || merchants.value[0];
  if (!target?.id) {
    showToast('请先选择商家');
    return;
  }
  router.push({path: '/board', query: {merchantId: target.id, merchantName: target.shopName}});
};

const scrollToList = () => {
  listRef.value?.scrollIntoView({behavior: 'smooth'});
};

onMounted(refreshNearby);
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f6f7fb;
  padding-bottom: 56px;
}

.header {
  background: #fff;
  padding: 8px 12px 2px;
  border-bottom: 1px solid #f0f0f0;
}

.loc {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #355070;
  margin-bottom: 6px;
}

.hero {
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  color: #fff;
  background: linear-gradient(135deg, #1d4e89, #00a6a6);
}

.hero h2 {
  margin: 0;
  font-size: 20px;
}

.hero p {
  margin: 8px 0 0;
  opacity: 0.92;
  font-size: 13px;
}

.quick-grid {
  margin: 8px 0;
  background: #fff;
}

.merchant-card {
  margin: 10px 12px;
  border-radius: 12px;
  overflow: hidden;
}
</style>
