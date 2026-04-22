<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sider">
      <div class="brand">
        <span class="brand-dot"></span>
        <div>
          <div class="brand-title">PetBoard</div>
          <div class="brand-sub">运营管理后台</div>
        </div>
      </div>

      <el-menu :default-active="$route.path" router class="side-menu">
        <el-menu-item index="/dashboard">
          <el-icon>
            <DataBoard/>
          </el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon>
            <User/>
          </el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/merchants">
          <el-icon>
            <Shop/>
          </el-icon>
          <span>商家审核</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="title">{{ $route.meta?.title || '管理后台' }}</div>
        <div class="header-right">
          <span class="welcome">{{ today }} · {{ user?.username || '管理员' }}</span>
          <el-button type="danger" plain size="small" @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import {computed, ref} from 'vue';
import {useRouter} from 'vue-router';
import {ElMessage} from 'element-plus';
import {DataBoard, Shop, User} from '@element-plus/icons-vue';

const router = useRouter();
const user = ref(JSON.parse(localStorage.getItem('adminUser') || '{}'));

const today = computed(() => new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: '2-digit',
  day: '2-digit'
}));

const logout = () => {
  localStorage.removeItem('adminToken');
  localStorage.removeItem('adminUser');
  ElMessage.success('已退出登录');
  router.replace('/login');
};
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  background: #f4f7fb;
}

.sider {
  background: linear-gradient(180deg, #133154 0%, #0f2742 100%);
  color: #fff;
}

.brand {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.brand-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #38bdf8;
  box-shadow: 0 0 0 6px rgba(56, 189, 248, 0.18);
}

.brand-title {
  font-size: 17px;
  font-weight: 700;
  line-height: 1;
}

.brand-sub {
  margin-top: 4px;
  font-size: 12px;
  opacity: 0.75;
}

.side-menu {
  border-right: none;
  background: transparent;
}

.side-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.82);
}

.side-menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: rgba(56, 189, 248, 0.22);
}

.header {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid #e8eef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.title {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.welcome {
  color: #4b5563;
  font-size: 13px;
}

.main {
  padding: 18px;
}
</style>
