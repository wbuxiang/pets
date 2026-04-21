<template>
  <el-container class="layout-container">
    <el-aside width="200px">
      <div class="logo">PetBoard 管理后台</div>
      <el-menu :default-active="$route.path" router>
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
      <el-header>
        <div class="header-right">
          <span>{{ user?.username }}</span>
          <el-button type="danger" size="small" @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import {ref} from 'vue';
import {useRouter} from 'vue-router';
import {ElMessage} from 'element-plus';
import {DataBoard, Shop, User} from '@element-plus/icons-vue';

const router = useRouter();
const user = ref(JSON.parse(localStorage.getItem('adminUser') || '{}'));

const logout = () => {
  localStorage.removeItem('adminToken');
  localStorage.removeItem('adminUser');
  ElMessage.success('已退出登录');
  router.push('/login');
};
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.el-aside {
  background: #545c64;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: white;
  font-size: 18px;
  font-weight: bold;
}

.el-menu {
  border-right: none;
}

.el-header {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  background: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, .08);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
