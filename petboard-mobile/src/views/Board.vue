<template>
  <div class="board-page">
    <van-nav-bar title="寄养看板"/>
    <van-tabs v-model:active="activeTab" @change="onTabChange">
      <van-tab title="找寄养" name="0"></van-tab>
      <van-tab title="提供寄养" name="1"></van-tab>
    </van-tabs>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list
          v-model:loading="loading"
          :finished="finished"
          finished-text="没有更多了"
          @load="onLoad"
      >
        <van-cell
            v-for="item in boardList"
            :key="item.id"
            :title="item.title"
            :label="item.content"
            @click="viewDetail(item.id)"
        >
          <template #extra>
            <van-tag type="primary">{{ item.expectedPrice }}元/天</van-tag>
          </template>
        </van-cell>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import {ref} from 'vue';
import {listPublicBoards} from '@/api/board';
import {useRouter} from 'vue-router';

const router = useRouter();
const activeTab = ref(0);
const boardList = ref([]);
const loading = ref(false);
const finished = ref(false);
const refreshing = ref(false);
const pageNum = ref(1);

const onLoad = async () => {
  try {
    const res = await listPublicBoards({
      boardType: activeTab.value,
      pageNum: pageNum.value,
      pageSize: 10
    });
    boardList.value = [...boardList.value, ...res.data.records];
    loading.value = false;
    if (res.data.pages <= pageNum.value) {
      finished.value = true;
    } else {
      pageNum.value++;
    }
  } catch (err) {
    loading.value = false;
    finished.value = true;
  }
};

const onRefresh = async () => {
  pageNum.value = 1;
  finished.value = false;
  boardList.value = [];
  await onLoad();
  refreshing.value = false;
};

const onTabChange = () => {
  pageNum.value = 1;
  finished.value = false;
  boardList.value = [];
  onLoad();
};

const viewDetail = (id) => {
  router.push(`/board/${id}`);
};
</script>

<style scoped>
.board-page {
  min-height: 100vh;
  background: #f7f8fa;
  padding-bottom: 50px;
}
</style>
