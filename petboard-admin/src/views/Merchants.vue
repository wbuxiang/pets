<template>
  <div class="merchants-page">
    <el-card shadow="never" class="page-card">
      <template #header>
        <div class="card-header">
          <div>商家资质审核</div>
          <div class="total">共 {{ total }} 条</div>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane label="待审核" name="0"/>
        <el-tab-pane label="已通过" name="1"/>
        <el-tab-pane label="已拒绝" name="2"/>
      </el-tabs>

      <el-table :data="merchantList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="88"/>
        <el-table-column prop="shopName" label="店铺名称" min-width="160"/>
        <el-table-column prop="phone" label="联系电话" min-width="128"/>
        <el-table-column label="地区" min-width="130">
          <template #default="{ row }">{{
              [row.province, row.city, row.district].filter(Boolean).join(' / ') || '-'
            }}
          </template>
        </el-table-column>
        <el-table-column prop="price" label="参考价格(元/天)" width="130"/>
        <el-table-column prop="rating" label="评分" width="90"/>

        <el-table-column prop="auditStatus" label="审核状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTypeMap[row.auditStatus] || 'info'">{{
                statusTextMap[row.auditStatus] || '未知'
              }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="auditRemark" label="审核备注" min-width="170" show-overflow-tooltip/>

        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <template v-if="row.auditStatus === 0">
              <el-button size="small" type="success" @click="openAuditDialog(row, 1)">通过</el-button>
              <el-button size="small" type="danger" @click="openAuditDialog(row, 2)">拒绝</el-button>
            </template>
            <span v-else class="muted">已处理</span>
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

    <el-dialog v-model="auditDialogVisible" :title="auditForm.auditStatus === 1 ? '通过审核' : '拒绝审核'"
               width="520px">
      <el-form label-position="top">
        <el-form-item label="店铺名称">
          <el-input :model-value="auditForm.shopName" disabled/>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input
              v-model="auditForm.auditRemark"
              type="textarea"
              :rows="4"
              maxlength="200"
              show-word-limit
              placeholder="可填写审核意见（拒绝时建议填写原因）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditSubmitting" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {onMounted, reactive, ref} from 'vue';
import {ElMessage} from 'element-plus';
import request from '@/utils/request';

const activeTab = ref('0');
const loading = ref(false);
const merchantList = ref([]);
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);

const auditDialogVisible = ref(false);
const auditSubmitting = ref(false);
const auditForm = reactive({
  merchantId: null,
  shopName: '',
  auditStatus: 1,
  auditRemark: ''
});

const statusTextMap = {
  0: '待审核',
  1: '已通过',
  2: '已拒绝'
};

const statusTypeMap = {
  0: 'warning',
  1: 'success',
  2: 'danger'
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await request.get('/merchant/audit/all', {
      params: {
        auditStatus: Number(activeTab.value),
        current: pageNum.value,
        size: pageSize.value
      }
    });
    const page = res.data || {};
    merchantList.value = Array.isArray(page.records) ? page.records : [];
    total.value = Number(page.total || 0);
  } catch (error) {
    if (activeTab.value === '0') {
      const fallback = await request.get('/admin/merchants/pending', {
        params: {pageNum: pageNum.value, pageSize: pageSize.value}
      });
      const page = fallback.data || {};
      merchantList.value = Array.isArray(page.records) ? page.records : [];
      total.value = Number(page.total || 0);
    } else {
      throw error;
    }
  } finally {
    loading.value = false;
  }
};

const onTabChange = () => {
  pageNum.value = 1;
  loadData();
};

const openAuditDialog = (row, status) => {
  auditForm.merchantId = row.id;
  auditForm.shopName = row.shopName;
  auditForm.auditStatus = status;
  auditForm.auditRemark = '';
  auditDialogVisible.value = true;
};

const submitAudit = async () => {
  if (!auditForm.merchantId) return;

  auditSubmitting.value = true;
  try {
    await request.post('/merchant/audit/handle', {
      merchantId: auditForm.merchantId,
      auditStatus: auditForm.auditStatus,
      auditRemark: auditForm.auditRemark
    });
  } catch {
    await request.put(`/admin/merchant/audit/${auditForm.merchantId}`, null, {
      params: {
        auditStatus: auditForm.auditStatus,
        auditRemark: auditForm.auditRemark
      }
    });
  } finally {
    auditSubmitting.value = false;
  }

  ElMessage.success('审核操作已提交');
  auditDialogVisible.value = false;
  loadData();
};

onMounted(loadData);
</script>

<style scoped>
.merchants-page {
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
}

.total {
  color: #6b7280;
  font-size: 13px;
}

.pager {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.muted {
  color: #9ca3af;
  font-size: 12px;
}
</style>
