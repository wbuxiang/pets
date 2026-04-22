<template>
  <div class="page">
    <van-nav-bar title="寄养看板"/>

    <van-tabs v-model:active="activeType" @change="reload">
      <van-tab title="找寄养" :name="0"/>
      <van-tab title="提供寄养" :name="1"/>
    </van-tabs>

    <div class="toolbar">
      <van-search v-model="keyword" placeholder="按标题搜索"/>
      <van-button type="primary" size="small" @click="showPublish = true">发布</van-button>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="reload">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多" @load="loadMore">
        <van-empty v-if="filteredList.length === 0 && !loading" description="暂无帖子"/>
        <van-cell
            v-for="item in filteredList"
            :key="item.id"
            :title="item.title"
            :label="item.content"
        >
          <template #value>
            <div class="side">
              <van-tag type="warning">¥{{ Number(item.expectedPrice || item.actualPrice || 0).toFixed(0) }}/天</van-tag>
              <span class="meta">{{ item.city || '同城' }}</span>
            </div>
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>

    <van-popup v-model:show="showPublish" round position="bottom" :style="{ height: '72%' }">
      <div class="popup-wrap">
        <h3>发布寄养帖子</h3>
        <van-form @submit="submitBoard">
          <van-field v-model="form.title" label="标题" placeholder="一句话描述需求" required/>
          <van-field v-model="form.content" label="内容" type="textarea" rows="3" placeholder="宠物性格、喂养要求等"
                     required/>
          <van-field v-model.number="form.expectedPrice" label="预算(元/天)" type="number" required/>
          <van-field label="宠物类型">
            <template #input>
              <van-radio-group v-model="form.petType" direction="horizontal">
                <van-radio :name="1">猫</van-radio>
                <van-radio :name="2">狗</van-radio>
                <van-radio :name="3">其他</van-radio>
              </van-radio-group>
            </template>
          </van-field>
          <div style="margin: 16px;">
            <van-button round block native-type="submit" type="primary" :loading="submitting">提交发布</van-button>
          </div>
        </van-form>
      </div>
    </van-popup>

    <mobile-tabbar/>
  </div>
</template>

<script setup>
import {computed, onMounted, ref} from 'vue';
import {showToast} from 'vant';
import {listPublicBoards, publishNeedBoarding, publishOfferBoarding} from '@/api/board';
import MobileTabbar from '@/components/MobileTabbar.vue';

const activeType = ref(0);
const keyword = ref('');
const loading = ref(false);
const refreshing = ref(false);
const finished = ref(false);
const pageNum = ref(1);
const pageSize = 10;
const boardList = ref([]);

const showPublish = ref(false);
const submitting = ref(false);
const form = ref({
  title: '',
  content: '',
  petType: 1,
  expectedPrice: 100
});

const filteredList = computed(() => {
  const key = keyword.value.trim();
  if (!key) return boardList.value;
  return boardList.value.filter((item) =>
      (item.title || '').includes(key) || (item.content || '').includes(key)
  );
});

const loadMore = async () => {
  loading.value = true;
  try {
    const res = await listPublicBoards({
      boardType: activeType.value,
      pageNum: pageNum.value,
      pageSize
    });
    const page = res.data || {};
    const records = Array.isArray(page.records) ? page.records : [];
    boardList.value = [...boardList.value, ...records];
    const pages = page.pages || 1;
    if (pageNum.value >= pages) {
      finished.value = true;
    } else {
      pageNum.value += 1;
    }
  } catch (error) {
    finished.value = true;
    showToast('加载看板失败');
  } finally {
    loading.value = false;
    refreshing.value = false;
  }
};

const reload = async () => {
  pageNum.value = 1;
  finished.value = false;
  boardList.value = [];
  await loadMore();
};

const submitBoard = async () => {
  submitting.value = true;
  try {
    const payload = {
      ...form.value,
      boardType: activeType.value,
      city: '杭州',
      province: '浙江',
      district: '西湖区'
    };
    if (activeType.value === 0) {
      await publishNeedBoarding(payload);
    } else {
      await publishOfferBoarding(payload);
    }
    showToast('发布成功');
    showPublish.value = false;
    form.value = {title: '', content: '', petType: 1, expectedPrice: 100};
    reload();
  } catch (error) {
    showToast('发布失败，请检查账号角色权限');
  } finally {
    submitting.value = false;
  }
};

onMounted(reload);
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #fff;
  padding-bottom: 56px;
}

.toolbar {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
  padding: 8px 12px;
  background: #f8f9fc;
}

.side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.meta {
  font-size: 12px;
  color: #999;
}

.popup-wrap {
  padding: 16px 0;
}

.popup-wrap h3 {
  margin: 0 16px 10px;
}
</style>
