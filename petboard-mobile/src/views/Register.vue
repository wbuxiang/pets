<template>
  <div class="register-page">
    <van-nav-bar title="注册" left-arrow @click-left="$router.back()"/>

    <div class="form-container">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
              v-model="username"
              name="username"
              label="用户名"
              placeholder="请输入用户名"
              :rules="[{ required: true, message: '请输入用户名' }]"
          />
          <van-field
              v-model="password"
              type="password"
              name="password"
              label="密码"
              placeholder="请输入密码"
              :rules="[{ required: true, message: '请输入密码' }]"
          />
          <van-field
              v-model="phone"
              name="phone"
              label="手机号"
              placeholder="请输入手机号"
              :rules="[
              { required: true, message: '请输入手机号' },
              { pattern: /^1\d{10}$/, message: '手机号格式不正确' }
            ]"
          />
        </van-cell-group>

        <div class="actions">
          <van-button round block type="primary" native-type="submit" :loading="loading">立即注册</van-button>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue';
import {useRouter} from 'vue-router';
import {register} from '@/api/auth';
import {showToast} from 'vant';

const router = useRouter();
const username = ref('');
const password = ref('');
const phone = ref('');
const loading = ref(false);

const onSubmit = async () => {
  loading.value = true;
  try {
    await register({
      username: username.value,
      password: password.value,
      phone: phone.value,
      role: 0
    });
    showToast('注册成功，请登录');
    router.replace('/login');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.form-container {
  padding: 18px 0;
}

.actions {
  margin: 20px 16px;
}
</style>
