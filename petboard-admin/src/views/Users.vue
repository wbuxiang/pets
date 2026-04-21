<template>
  <div class="users-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <el-input v-model="searchPhone" placeholder="搜索手机号" style="width: 200px" @keyup.enter="loadData"/>
        </div>
      </template>
      <el-table :data="userList" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="username" label="用户名"/>
        <el-table-column prop="phone" label="手机号"/>
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            {{ ['普通用户', '商家', '管理员'][row.role] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="toggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
          v-model:current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          @current-change="loadData"
          style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {ElMessage} from 'element-plus';
import request from '@/utils/request';

const userList = ref([]);
const loading = ref(false);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const searchPhone = ref('');

const loadData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/admin/users', {
      params: {phone: searchPhone.value, pageNum: pageNum.value, pageSize: pageSize.value}
    });
    userList.value = res.data.records;
    total.value = res.data.total;
  } catch (err) {
    console.error(err);
  } finally {
    loading.value = false;
  }
};

const toggleStatus = async (row) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1;
    await request.put(`/admin/user/status/${row.id}`, null, {params: {status: newStatus}});
    ElMessage.success('操作成功');
    loadData();
  } catch (err) {
    console.error(err);
  }
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.users-page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
