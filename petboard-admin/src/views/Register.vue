<template>
  <div class="register-page">
    <el-card class="register-card" shadow="never">
      <template #header>
        <div class="title">后台账号注册</div>
      </template>

      <el-alert title="管理员账号由平台分配；此处默认注册商家账号" type="info" show-icon :closable="false"
                class="mb-12"/>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="onSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" clearable/>
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" clearable/>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" clearable/>
        </el-form-item>

        <el-button type="primary" class="submit-btn" :loading="loading" @click="onSubmit">注册商家账号</el-button>
        <el-button class="submit-btn mt-10" @click="router.push('/login')">返回登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import {reactive, ref} from 'vue';
import {ElMessage} from 'element-plus';
import {useRouter} from 'vue-router';
import request from '@/utils/request';

const router = useRouter();
const formRef = ref(null);
const loading = ref(false);
const form = reactive({
  username: '',
  phone: '',
  password: '',
  role: 1
});

const rules = {
  username: [{required: true, message: '请输入用户名', trigger: 'blur'}],
  phone: [
    {required: true, message: '请输入手机号', trigger: 'blur'},
    {pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur'}
  ],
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
    await request.post('/auth/register', {...form});
    ElMessage.success('注册成功，请登录');
    router.replace('/login');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #eef6ff, #edf8f0);
  padding: 24px;
}

.register-card {
  width: 420px;
  border: 1px solid #d6e3f2;
  border-radius: 16px;
}

.title {
  font-weight: 600;
  font-size: 18px;
}

.submit-btn {
  width: 100%;
}

.mt-10 {
  margin-top: 10px;
}

.mb-12 {
  margin-bottom: 12px;
}
</style>
