<template>
  <div class="booking-page">
    <van-nav-bar title="确认预约" left-arrow @click-left="$router.back()"/>

    <van-cell-group inset>
      <van-cell title="服务商家" :value="merchantName || '平台推荐商家'"/>

      <van-field label="选择宠物" is-link readonly :model-value="selectedPetLabel" @click="showPetPicker = true"/>
      <van-field label="寄养日期" is-link readonly :model-value="dateRangeText" @click="showCalendar = true"/>
    </van-cell-group>

    <van-cell-group inset title="推荐笼舍" class="mt-10">
      <div v-if="cageOptions.length === 0" class="section-empty">暂无可用笼舍，请调整日期重试</div>
      <van-radio-group v-else v-model="selectedCageId">
        <van-cell v-for="item in cageOptions" :key="item.cageId" clickable @click="selectedCageId = item.cageId">
          <template #title>
            <div class="cage-name">{{ item.cageName }}</div>
            <div class="cage-desc">{{ cageTypeText(item.cageType) }} · 可用 {{ item.availableCount }} 间</div>
          </template>
          <template #value>
            <div class="cage-right">
              <div class="cage-price">¥{{ Number(item.basePrice || 0).toFixed(0) }}/天</div>
              <van-radio :name="item.cageId"/>
            </div>
          </template>
        </van-cell>
      </van-radio-group>
    </van-cell-group>

    <van-cell-group inset title="增值服务" class="mt-10">
      <div v-if="serviceOptions.length === 0" class="section-empty">该商家暂无增值服务</div>
      <van-checkbox-group v-else v-model="extraServices" class="extra-checkboxes">
        <van-checkbox v-for="item in serviceOptions" :key="item.id" :name="item.id" shape="square">
          {{ item.serviceName }}（¥{{ Number(item.price || 0).toFixed(0) }}）
        </van-checkbox>
      </van-checkbox-group>
    </van-cell-group>

    <van-cell-group inset title="保障服务" class="mt-10">
      <van-cell center title="宠物意外险" label="保额以平台保单为准">
        <template #right-icon>
          <van-switch v-model="hasInsurance" size="22"/>
        </template>
      </van-cell>
    </van-cell-group>

    <div class="agreement-section">
      <van-checkbox v-model="agreed" shape="square" icon-size="16px">我已阅读并同意《电子寄养服务协议》</van-checkbox>
    </div>

    <van-submit-bar :price="Math.round(totalPrice * 100)" button-text="提交订单" :disabled="!canSubmit"
                    @submit="onSubmit">
      <template #tip>
        预计费用：¥{{ totalPrice.toFixed(2) }}
      </template>
    </van-submit-bar>

    <van-popup v-model:show="showPetPicker" position="bottom" round>
      <van-picker
          :columns="petPickerColumns"
          @cancel="showPetPicker = false"
          @confirm="onConfirmPet"
          title="选择宠物"
      />
    </van-popup>

    <van-calendar
        v-model:show="showCalendar"
        type="range"
        :min-date="minDate"
        @confirm="onConfirmDate"
    />
  </div>
</template>

<script setup>
import {computed, onMounted, ref, watch} from 'vue';
import {showToast} from 'vant';
import {useRoute, useRouter} from 'vue-router';
import {listMyPets} from '@/api/pet';
import {recommendCages} from '@/api/schedule';
import {getMerchantServices} from '@/api/service';
import {calculatePrice} from '@/api/pricing';
import {createOrder} from '@/api/order';
import {generateAgreement, purchaseInsurance, signAgreement} from '@/api/agreement';

const route = useRoute();
const router = useRouter();

const merchantId = route.query.merchantId ? Number(route.query.merchantId) : null;
const merchantName = route.query.merchantName || '';

const minDate = new Date();
const showCalendar = ref(false);
const showPetPicker = ref(false);

const pets = ref([]);
const serviceOptions = ref([]);
const cageOptions = ref([]);

const selectedPetId = ref(null);
const selectedCageId = ref(null);
const extraServices = ref([]);
const hasInsurance = ref(false);
const agreed = ref(false);

const startDate = ref('');
const endDate = ref('');
const totalPrice = ref(0);
const submitting = ref(false);

const formatDate = (date) => {
  const y = date.getFullYear();
  const m = `${date.getMonth() + 1}`.padStart(2, '0');
  const d = `${date.getDate()}`.padStart(2, '0');
  return `${y}-${m}-${d}`;
};

const dayDiff = computed(() => {
  if (!startDate.value || !endDate.value) return 0;
  const s = new Date(startDate.value);
  const e = new Date(endDate.value);
  const diff = Math.round((e - s) / 86400000);
  return Math.max(diff, 1);
});

const selectedPet = computed(() => pets.value.find((x) => x.id === selectedPetId.value) || null);
const selectedPetLabel = computed(() => selectedPet.value ? `${selectedPet.value.name}（${petTypeText(selectedPet.value.type)}）` : '请选择');
const dateRangeText = computed(() => {
  if (!startDate.value || !endDate.value) return '请选择入住和离店日期';
  return `${startDate.value} 至 ${endDate.value}（${dayDiff.value} 天）`;
});
const canSubmit = computed(() => !!selectedPetId.value && !!selectedCageId.value && !!startDate.value && !!endDate.value && agreed.value && !submitting.value);
const petPickerColumns = computed(() => pets.value.map((p) => ({
  text: `${p.name}（${petTypeText(p.type)}）`,
  value: p.id
})));

const petTypeText = (type) => {
  const map = {1: '猫咪', 2: '狗狗', 3: '其他'};
  return map[type] || '未知';
};

const cageTypeText = (type) => {
  const map = {
    1: '猫舍',
    2: '小型犬舍',
    3: '中型犬舍',
    4: '大型犬舍',
    5: '豪华套房'
  };
  return map[type] || '标准笼舍';
};

const toDateTime = (date, end = false) => `${date} ${end ? '18:00:00' : '10:00:00'}`;

const loadPets = async () => {
  try {
    const res = await listMyPets({current: 1, size: 50});
    pets.value = Array.isArray(res.data?.records) ? res.data.records : [];
    if (pets.value.length > 0) {
      selectedPetId.value = pets.value[0].id;
    }
  } catch {
    pets.value = [];
  }
};

const loadServices = async () => {
  if (!merchantId) {
    serviceOptions.value = [];
    return;
  }
  try {
    const res = await getMerchantServices(merchantId);
    serviceOptions.value = (Array.isArray(res.data) ? res.data : []).filter((item) => item.status === 1 || item.status === undefined);
  } catch {
    serviceOptions.value = [];
  }
};

const loadCages = async () => {
  if (!merchantId || !selectedPet.value || !startDate.value || !endDate.value) {
    cageOptions.value = [];
    selectedCageId.value = null;
    return;
  }

  try {
    const res = await recommendCages({
      merchantId,
      petType: selectedPet.value.type,
      startTime: toDateTime(startDate.value, false),
      endTime: toDateTime(endDate.value, true)
    });
    cageOptions.value = Array.isArray(res.data) ? res.data : [];
    if (cageOptions.value.length > 0 && !selectedCageId.value) {
      selectedCageId.value = cageOptions.value[0].cageId;
    }
  } catch {
    cageOptions.value = [];
    selectedCageId.value = null;
  }
};

const recalcPrice = async () => {
  if (!selectedCageId.value || !startDate.value || !endDate.value) {
    totalPrice.value = 0;
    return;
  }

  try {
    const res = await calculatePrice({
      cageId: selectedCageId.value,
      startDate: startDate.value,
      endDate: endDate.value,
      extraServiceIds: extraServices.value,
      hasInsurance: hasInsurance.value
    });
    totalPrice.value = Number(res.data || 0);
  } catch {
    const selectedCage = cageOptions.value.find((x) => x.cageId === selectedCageId.value);
    const cageBase = Number(selectedCage?.basePrice || 0);
    const extraTotal = serviceOptions.value
        .filter((s) => extraServices.value.includes(s.id))
        .reduce((sum, s) => sum + Number(s.price || 0), 0);
    totalPrice.value = cageBase * dayDiff.value + extraTotal + (hasInsurance.value ? 25 : 0);
  }
};

const onConfirmDate = (dates) => {
  const [start, end] = dates;
  startDate.value = formatDate(start);
  endDate.value = formatDate(end || start);
  showCalendar.value = false;
};

const onConfirmPet = ({selectedOptions}) => {
  const option = selectedOptions?.[0];
  if (option?.value) {
    selectedPetId.value = option.value;
  }
  showPetPicker.value = false;
};

const onSubmit = async () => {
  if (!canSubmit.value) {
    showToast('请完善预约信息并勾选协议');
    return;
  }

  if (!merchantId) {
    showToast('缺少商家信息，请从首页重新进入');
    return;
  }

  submitting.value = true;
  try {
    const remarkText = serviceOptions.value
        .filter((s) => extraServices.value.includes(s.id))
        .map((s) => s.serviceName)
        .join('、');

    const res = await createOrder({
      merchantId,
      petId: selectedPetId.value,
      cageId: selectedCageId.value,
      startTime: `${startDate.value}T10:00:00`,
      endTime: `${endDate.value}T18:00:00`,
      totalPrice: totalPrice.value,
      agreementSigned: 1,
      insurancePurchased: hasInsurance.value ? 1 : 0,
      remark: remarkText ? `增值服务：${remarkText}` : ''
    });

    const orderId = res.data?.id;
    const user = JSON.parse(localStorage.getItem('user') || '{}');

    if (orderId) {
      await generateAgreement(orderId).catch(() => {
      });
      await signAgreement(orderId, user.username || 'mobile-user').catch(() => {
      });
      if (hasInsurance.value) {
        await purchaseInsurance(orderId).catch(() => {
        });
      }
    }

    showToast('订单提交成功');
    router.replace('/order');
  } finally {
    submitting.value = false;
  }
};

onMounted(async () => {
  const tomorrow = new Date(Date.now() + 86400000);
  const dayAfterTomorrow = new Date(Date.now() + 2 * 86400000);
  startDate.value = formatDate(tomorrow);
  endDate.value = formatDate(dayAfterTomorrow);

  await Promise.all([loadPets(), loadServices()]);
  await loadCages();
  await recalcPrice();
});

watch([selectedPetId, startDate, endDate], async () => {
  await loadCages();
  await recalcPrice();
});

watch([selectedCageId, extraServices, hasInsurance], recalcPrice, {deep: true});
</script>

<style scoped>
.booking-page {
  background: #f7f8fa;
  min-height: 100vh;
  padding-bottom: 60px;
}

.mt-10 {
  margin-top: 10px;
}

.section-empty {
  padding: 14px 16px;
  color: #909399;
  font-size: 13px;
}

.extra-checkboxes {
  padding: 10px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #fff;
}

.agreement-section {
  padding: 20px 16px;
  font-size: 14px;
}

.cage-name {
  font-size: 14px;
  color: #1f2937;
}

.cage-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #6b7280;
}

.cage-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cage-price {
  color: #ef4444;
  font-size: 13px;
}
</style>
