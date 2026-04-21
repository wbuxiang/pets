<template>
  <div class="merchants-page">
    <el-card>
      <template #header>
        <span>商家审核</span>
      </template>
      <el-tabs v-model="activeTab" @tab-change="loadData">
        <el-tab-pane label="待审核" name="0"></el-tab-pane>
        <el-tab-pane label="已通过" name="1"></el-tab-pane>
        <el-tab-pane label="已拒绝" name="2"></el-tab-pane>
      </el-tabs>
      <el-table :data="merchantList" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="shopName" label="店铺名称"/>
        <el-table-column prop="phone" label="联系电话"/>
        <el-table-column prop="address" label="地址"/>
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="['warning', 'success', 'danger'][row.auditStatus] || 'info'">
              {{ ['待审核', '已通过', '已拒绝'][row.auditStatus] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 0">
              <el-button type="success" size="small" @click="auditMerchant(row.id, 1)">通过</el-button>
              <el-button type="danger" size="small" @click="auditMerchant(row.id, 2)">拒绝</el-button>
            </template>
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

const merchantList = ref([]);
const activeTab = ref('0');
const loading = ref(false);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);

const loadData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/admin/merchants/pending', {
      params: {pageNum: pageNum.value, pageSize: pageSize.value}
    });
    merchantList.value = res.data.records;
    total.value = res.data.total;
  } catch (err) {
    console.error(err);
  } finally {
    loading.value = false;
  }
};

const auditMerchant = async (id, status) => {
  try {
    await request.put(`/admin/merchant/audit/${id}`, null, {
      params: {status, remark: ''}
    });
    ElMessage.success('审核成功');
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
.merchants-page {
  padding: 20px;
}
</style>
