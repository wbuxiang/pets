<template>
  <div class="users-page">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <div class="left">
            <el-input
                v-model="filters.phone"
                placeholder="按手机号搜索"
                clearable
                style="width: 220px"
                @keyup.enter="handleSearch"
            />
            <el-select v-model="filters.role" placeholder="角色" clearable style="width: 140px" @change="handleSearch">
              <el-option label="普通用户" :value="0"/>
              <el-option label="商家" :value="1"/>
              <el-option label="管理员" :value="2"/>
            </el-select>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </div>
          <div class="right">共 {{ total }} 条</div>
        </div>
      </template>

      <el-table :data="userList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="90"/>
        <el-table-column prop="username" label="用户名" min-width="130"/>
        <el-table-column prop="phone" label="手机号" min-width="130"/>
        <el-table-column prop="email" label="邮箱" min-width="180"/>

        <el-table-column prop="role" label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="roleTypeMap[row.role] || 'info'">{{ roleTextMap[row.role] || '未知' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="注册时间" min-width="170"/>

        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
                size="small"
                :type="row.status === 1 ? 'danger' : 'success'"
                :disabled="row.role === 2"
                @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import {onMounted, reactive, ref} from 'vue';
import {ElMessage} from 'element-plus';
import request from '@/utils/request';

const loading = ref(false);
const userList = ref([]);
const total = ref(0);
const pageNum = ref(1);
const pageSize = ref(10);

const filters = reactive({
  phone: '',
  role: undefined
});

const roleTextMap = {
  0: '普通用户',
  1: '商家',
  2: '管理员'
};

const roleTypeMap = {
  0: 'info',
  1: 'warning',
  2: 'primary'
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/admin/users', {
      params: {
        phone: filters.phone || undefined,
        role: filters.role,
        pageNum: pageNum.value,
        pageSize: pageSize.value
      }
    });

    const page = res.data || {};
    userList.value = Array.isArray(page.records) ? page.records : [];
    total.value = Number(page.total || 0);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  pageNum.value = 1;
  loadData();
};

const handleReset = () => {
  filters.phone = '';
  filters.role = undefined;
  pageNum.value = 1;
  loadData();
};

const toggleStatus = async (row) => {
  const nextStatus = row.status === 1 ? 0 : 1;
  await request.put(`/admin/user/status/${row.id}`, null, {
    params: {status: nextStatus}
  });
  ElMessage.success('操作成功');
  loadData();
};

onMounted(loadData);
</script>

<style scoped>
.users-page {
  padding: 2px;
}

.page-card {
  border: 1px solid #e6edf6;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.right {
  color: #6b7280;
  font-size: 13px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 960px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .left {
    flex-wrap: wrap;
  }
}
</style>
