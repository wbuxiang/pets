<template>
  <el-card>
    <template #header>
      <div class="toolbar">
        <span>动态定价规则</span>
        <el-button type="primary" @click="openCreate">新增规则</el-button>
      </div>
    </template>

    <el-table :data="rows" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80"/>
      <el-table-column prop="ruleName" label="规则名称" min-width="180"/>
      <el-table-column label="类型" width="120">
        <template #default="{ row }">{{ typeText(row.ruleType) }}</template>
      </el-table-column>
      <el-table-column prop="coefficient" label="系数" width="90"/>
      <el-table-column prop="startDate" label="开始日期" width="120"/>
      <el-table-column prop="endDate" label="结束日期" width="120"/>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip/>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑规则' : '新增规则'" width="620px">
      <el-form label-width="92px">
        <el-form-item label="规则名称">
          <el-input v-model="form.ruleName"/>
        </el-form-item>
        <el-form-item label="规则类型">
          <el-select v-model="form.ruleType" style="width: 100%">
            <el-option label="节假日溢价" :value="1"/>
            <el-option label="长期折扣" :value="2"/>
            <el-option label="会员折扣" :value="3"/>
          </el-select>
        </el-form-item>
        <el-form-item label="系数">
          <el-input-number v-model="form.coefficient" :min="0.1" :max="3" :step="0.05" :precision="2"/>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="enabled"/>
        </el-form-item>
        <el-form-item label="规则说明">
          <el-input v-model="form.description" type="textarea" :rows="3"/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import {onMounted, ref} from 'vue';
import {ElMessage, ElMessageBox} from 'element-plus';
import {
  createPricingRule,
  deletePricingRule,
  listPricingRules,
  updatePricingRule
} from '@/api/admin';

const loading = ref(false);
const rows = ref([]);

const dialog = ref(false);
const enabled = ref(true);
const form = ref({
  id: null,
  ruleName: '',
  ruleType: 1,
  coefficient: 1,
  startDate: '',
  endDate: '',
  status: 1,
  description: ''
});

const typeText = (t) => ({1: '节假日溢价', 2: '长期折扣', 3: '会员折扣'}[t] || '其他');

const load = async () => {
  loading.value = true;
  try {
    const res = await listPricingRules();
    rows.value = Array.isArray(res.data) ? res.data : [];
  } catch {
    ElMessage.error('加载定价规则失败');
  } finally {
    loading.value = false;
  }
};

const openCreate = () => {
  form.value = {
    id: null,
    ruleName: '',
    ruleType: 1,
    coefficient: 1,
    startDate: '',
    endDate: '',
    status: 1,
    description: ''
  };
  enabled.value = true;
  dialog.value = true;
};

const openEdit = (row) => {
  form.value = {...row};
  enabled.value = row.status === 1;
  dialog.value = true;
};

const submit = async () => {
  try {
    const payload = {...form.value, status: enabled.value ? 1 : 0};
    if (payload.id) await updatePricingRule(payload);
    else await createPricingRule(payload);
    ElMessage.success('保存成功');
    dialog.value = false;
    load();
  } catch {
    ElMessage.error('保存失败');
  }
};

const remove = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除规则“${row.ruleName}”吗？`, '删除确认', {type: 'warning'});
    await deletePricingRule(row.id);
    ElMessage.success('删除成功');
    load();
  } catch {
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
</style>
