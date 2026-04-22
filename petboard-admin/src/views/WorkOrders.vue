<template>
  <el-card>
    <template #header>
      <div class="toolbar">
        <span>应急工单与纠纷仲裁</span>
        <div class="filters">
          <el-select v-model="status" clearable placeholder="状态" style="width: 120px" @change="reload">
            <el-option label="待处理" :value="0"/>
            <el-option label="处理中" :value="1"/>
            <el-option label="已完结" :value="2"/>
            <el-option label="已驳回" :value="3"/>
          </el-select>
          <el-select v-model="type" clearable placeholder="类型" style="width: 120px" @change="reload">
            <el-option label="投诉" :value="1"/>
            <el-option label="退款" :value="2"/>
            <el-option label="医疗" :value="3"/>
          </el-select>
          <el-button @click="load">刷新</el-button>
        </div>
      </div>
    </template>

    <el-table :data="rows" stripe v-loading="loading">
      <el-table-column prop="id" label="工单ID" width="100"/>
      <el-table-column prop="orderId" label="订单ID" width="120"/>
      <el-table-column label="类型" width="90">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column prop="content" label="问题描述" min-width="260" show-overflow-tooltip/>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleResult" label="处理结果" min-width="180" show-overflow-tooltip/>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="openHandle(row, 2)">通过</el-button>
          <el-button size="small" type="danger" @click="openHandle(row, 3)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination v-model:current-page="pageNum" :page-size="pageSize" :total="total" layout="prev, pager, next"
                     @current-change="load"/>
    </div>

    <el-dialog v-model="dialog" title="工单处理意见" width="520px">
      <el-input v-model="handleResult" type="textarea" :rows="4" placeholder="请输入处理说明"/>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">提交</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {ElMessage} from 'element-plus';
import {handleWorkOrder, listAdminWorkOrders} from '@/api/admin';

const loading = ref(false);
const rows = ref([]);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const status = ref(undefined);
const type = ref(undefined);

const dialog = ref(false);
const current = ref(null);
const targetStatus = ref(2);
const handleResult = ref('');

const statusText = (s) => ({0: '待处理', 1: '处理中', 2: '已完结', 3: '已驳回'}[s] || '未知');
const statusTag = (s) => ({0: 'warning', 1: 'primary', 2: 'success', 3: 'danger'}[s] || 'info');
const typeText = (t) => ({1: '投诉', 2: '退款', 3: '医疗'}[t] || '其他');

const load = async () => {
  loading.value = true;
  try {
    const res = await listAdminWorkOrders({
      status: status.value,
      type: type.value,
      current: pageNum.value,
      size: pageSize.value
    });
    rows.value = res.data?.records || [];
    total.value = res.data?.total || 0;
  } catch {
    ElMessage.error('加载工单失败');
  } finally {
    loading.value = false;
  }
};

const reload = () => {
  pageNum.value = 1;
  load();
};

const openHandle = (row, st) => {
  current.value = row;
  targetStatus.value = st;
  handleResult.value = st === 2 ? '审核通过，平台已介入处理。' : '审核驳回，请补充更完整证据。';
  dialog.value = true;
};

const submitHandle = async () => {
  try {
    await handleWorkOrder(current.value.id, targetStatus.value, handleResult.value);
    ElMessage.success('工单处理成功');
    dialog.value = false;
    load();
  } catch {
    ElMessage.error('工单处理失败');
  }
};

onMounted(load);
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filters {
  display: flex;
  gap: 8px;
}

.pager {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}
</style>
