<template>
  <div class="login-page">
    <div class="cover">
      <h1>PetBoard</h1>
      <p>安心寄养，过程透明</p>
    </div>

    <div class="form-container">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
              v-model="username"
              name="username"
              label="账号"
              placeholder="用户名 / 手机号 / 邮箱"
              :rules="[{ required: true, message: '请输入账号' }]"
          />
          <van-field
              v-model="password"
              type="password"
              name="password"
              label="密码"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
          />
        </van-cell-group>

        <div class="actions">
          <van-button round block type="primary" native-type="submit" :loading="loading">登录</van-button>
          <van-button round block plain type="primary" to="/register" class="mt-12">注册账号</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue';
import {useRouter} from 'vue-router';
import {login} from '@/api/auth';
import {showToast} from 'vant';

const router = useRouter();
const username = ref('');
const password = ref('');
const loading = ref(false);

const onSubmit = async () => {
  loading.value = true;
  try {
    const res = await login({
      username: username.value,
      password: password.value,
      frontendType: 'mobile'
    });
    localStorage.setItem('token', res.data.token);
    localStorage.setItem('user', JSON.stringify(res.data.user));
    showToast('登录成功');
    router.replace('/');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #eef6ff 0%, #f7fbf8 42%, #f7f8fa 100%);
}

.cover {
  padding: 56px 22px 20px;
  color: #1f3a5f;
}

.cover h1 {
  margin: 0;
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 0.4px;
}

.cover p {
  margin: 8px 0 0;
  color: #5f738b;
  font-size: 14px;
}

.form-container {
  padding: 8px 0;
}

.actions {
  margin: 20px 16px;
}

.mt-12 {
  margin-top: 12px;
}
</style>
