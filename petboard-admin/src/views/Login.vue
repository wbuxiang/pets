<template>
  <div class="login-page">
    <div class="login-cover">
      <h1>PetBoard 浏览器后台</h1>
      <p>管理员与商家统一入口</p>
    </div>

    <el-card class="login-card" shadow="never">
      <template #header>
        <div class="card-title">登录后台</div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :prefix-icon="User" placeholder="用户名 / 手机号 / 邮箱" clearable/>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" :prefix-icon="Lock" type="password" placeholder="请输入密码" show-password
                    clearable/>
        </el-form-item>

        <el-button type="primary" class="submit-btn" :loading="loading" @click="onSubmit">登录</el-button>
        <el-button class="submit-btn mt-10" @click="router.push('/register')">注册账号</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import {reactive, ref} from 'vue';
import {useRouter} from 'vue-router';
import {ElMessage} from 'element-plus';
import {Lock, User} from '@element-plus/icons-vue';
import request from '@/utils/request';

const router = useRouter();
const formRef = ref(null);
const loading = ref(false);
const form = reactive({username: '', password: ''});

const rules = {
  username: [{required: true, message: '请输入账号', trigger: 'blur'}],
  password: [{required: true, message: '请输入密码', trigger: 'blur'}]
};

const onSubmit = async () => {
  if (!formRef.value) return;
  try {
    await formRef.value.validate();
  } catch {
    return;
  }

  loading.value = true;
  try {
    const res = await request.post('/auth/login', {
      username: form.username,
      password: form.password,
      frontendType: 'web'
    });

    localStorage.setItem('adminToken', res.data.token);
    localStorage.setItem('adminUser', JSON.stringify(res.data.user));
    const role = Number(res.data?.user?.role);
    ElMessage.success('登录成功');
    router.replace(role === 1 ? '/merchant/resources' : '/dashboard');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f2f7ff 0%, #e8f5f0 100%);
  display: grid;
  grid-template-columns: 1.2fr 1fr;
}

.login-cover {
  padding: 72px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: #1f3a5f;
  background: radial-gradient(circle at 18% 20%, rgba(37, 99, 235, 0.16), transparent 38%), radial-gradient(circle at 82% 78%, rgba(14, 116, 144, 0.2), transparent 45%);
}

.login-cover h1 {
  margin: 0;
  font-size: 38px;
}

.login-cover p {
  margin: 10px 0 0;
  font-size: 16px;
  color: #355070;
}

.login-card {
  align-self: center;
  justify-self: center;
  width: 420px;
  border-radius: 16px;
  border: 1px solid #d6e3f2;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.submit-btn {
  width: 100%;
}

.mt-10 {
  margin-top: 10px;
}

@media (max-width: 960px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-cover {
    padding: 48px 24px 12px;
  }

  .login-card {
    width: calc(100% - 32px);
    margin: 0 16px 24px;
  }
}
</style>
