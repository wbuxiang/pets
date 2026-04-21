<template>
  <div class="my-page">
    <van-nav-bar title="个人中心"/>
    <div class="user-info">
      <van-cell-group inset>
        <van-cell :title="user?.username" icon="user-o"/>
        <van-cell :title="user?.phone || '未绑定手机号'" icon="phone-o"/>
      </van-cell-group>
    </div>

    <div class="menu-list">
      <van-cell-group inset>
        <van-cell title="我的宠物" icon="friends-o" is-link to="/my/pets"/>
        <van-cell title="我的帖子" icon="comment-o" is-link to="/my/boards"/>
        <van-cell title="修改资料" icon="setting-o" is-link to="/my/profile"/>
      </van-cell-group>
    </div>

    <div style="margin: 16px;">
      <van-button round block type="danger" @click="logout">退出登录</van-button>
    </div>
  </div>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {useRouter} from 'vue-router';
import {showToast} from 'vant';

const router = useRouter();
const user = ref(null);

onMounted(() => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    user.value = JSON.parse(userStr);
  }
});

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  showToast('已退出登录');
  router.push('/login');
};
</script>

<style scoped>
.my-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 50px;
}

.user-info {
  margin: 16px;
}

.menu-list {
  margin: 12px 16px;
}
</style>
