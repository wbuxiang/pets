<template>
  <div class="my-page">
    <van-nav-bar title="个人中心"/>

    <div class="user-panel">
      <div class="avatar">{{ user?.username?.slice(0, 1)?.toUpperCase() || 'U' }}</div>
      <div class="meta">
        <div class="name">{{ user?.username || '未登录用户' }}</div>
        <div class="phone">{{ user?.phone || '未绑定手机号' }}</div>
      </div>
    </div>

    <van-cell-group inset class="menu-list">
      <van-cell title="我的订单" icon="orders-o" is-link to="/order"/>
      <van-cell title="寄养看板" icon="apps-o" is-link to="/board"/>
      <van-cell title="服务动态" icon="clock-o" is-link to="/timeline"/>
    </van-cell-group>

    <div class="section-title">我的宠物</div>
    <div class="pet-list">
      <van-empty v-if="petList.length === 0" description="暂无宠物档案"/>
      <div v-else class="pet-card" v-for="pet in petList" :key="pet.id">
        <div>
          <div class="pet-name">{{ pet.name }}</div>
          <div class="pet-desc">{{ petTypeText(pet.type) }} · {{ pet.breed || '未填写品种' }}</div>
        </div>
        <van-tag type="primary">{{ pet.gender === 1 ? '公' : '母' }}</van-tag>
      </div>
    </div>

    <div class="logout-wrap">
      <van-button round block type="danger" @click="logout">退出登录</van-button>
    </div>

    <mobile-tabbar/>
  </div>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {useRouter} from 'vue-router';
import {showToast} from 'vant';
import {listMyPets} from '@/api/pet';
import MobileTabbar from '@/components/MobileTabbar.vue';

const router = useRouter();
const user = ref(null);
const petList = ref([]);

const petTypeText = (type) => {
  const map = {1: '猫咪', 2: '狗狗', 3: '其他'};
  return map[type] || '未知';
};

const loadPets = async () => {
  try {
    const res = await listMyPets({current: 1, size: 3});
    petList.value = Array.isArray(res.data?.records) ? res.data.records : [];
  } catch {
    petList.value = [];
  }
};

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  showToast('已退出登录');
  router.replace('/login');
};

onMounted(() => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    user.value = JSON.parse(userStr);
  }
  loadPets();
});
</script>

<style scoped>
.my-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 56px;
}

.user-panel {
  margin: 14px 16px;
  border-radius: 14px;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: #fff;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.24);
  display: grid;
  place-items: center;
  font-size: 18px;
  font-weight: 700;
}

.name {
  font-size: 16px;
  font-weight: 600;
}

.phone {
  margin-top: 4px;
  font-size: 12px;
  opacity: 0.9;
}

.menu-list {
  margin-top: 10px;
}

.section-title {
  margin: 16px 16px 10px;
  color: #475569;
  font-size: 13px;
}

.pet-list {
  margin: 0 16px;
}

.pet-card {
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.pet-name {
  font-size: 15px;
  color: #1f2937;
}

.pet-desc {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
}

.logout-wrap {
  margin: 16px;
}
</style>
