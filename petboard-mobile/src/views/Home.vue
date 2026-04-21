<template>
  <div class="home-page">
    <van-nav-bar title="宠物寄养"/>
    <div class="banner">
      <van-swipe class="my-swipe" :autoplay="3000" indicator-color="white">
        <van-swipe-item>
          <div class="swipe-content">专业宠物寄养服务</div>
        </van-swipe-item>
        <van-swipe-item>
          <div class="swipe-content">24小时贴心照顾</div>
        </van-swipe-item>
      </van-swipe>
    </div>

    <div class="menu-grid">
      <van-grid :column-num="2" :border="false">
        <van-grid-item icon="wap-home-o" text="寄养看板" to="/board"/>
        <van-grid-item icon="orders-o" text="我的订单" to="/order"/>
        <van-grid-item icon="friends-o" text="我的宠物" to="/my"/>
        <van-grid-item icon="setting-o" text="个人中心" to="/my"/>
      </van-grid>
    </div>
  </div>
</template>

<script setup>
import {onMounted} from 'vue';
import {useRouter} from 'vue-router';

const router = useRouter();

onMounted(() => {
  const token = localStorage.getItem('token');
  if (!token) {
    router.push('/login');
  }
});
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.banner {
  height: 180px;
}

.my-swipe {
  height: 100%;
}

.swipe-content {
  height: 180px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  font-weight: bold;
}

.menu-grid {
  margin-top: 12px;
  background: white;
}
</style>
