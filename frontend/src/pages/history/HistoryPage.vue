<template>
  <MainLayout>
    <div class="page">
      <h2>历史记录</h2>
      <div class="card">
        <el-form inline>
          <el-form-item label="关键字"><el-input v-model="keyword" /></el-form-item>
          <el-form-item label="场景">
            <el-select v-model="scenarioType" style="width:160px" clearable>
              <el-option label="开荒" value="OPENING" />
              <el-option label="打架" value="PVP" />
            </el-select>
          </el-form-item>
          <el-button @click="load">搜索</el-button>
        </el-form>
      </div>
      <div class="card" style="margin-top:12px;">
        <el-table :data="items" @row-click="onRowClick">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="scenarioType" label="场景" />
          <el-table-column prop="summaryText" label="摘要" />
        </el-table>
      </div>
      <HistoryDetailDrawer :visible="drawerVisible" :item="selected" @close="drawerVisible=false" />
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import MainLayout from '../../layouts/MainLayout.vue';
import { api } from '../../api';
import HistoryDetailDrawer from '../../components/history/HistoryDetailDrawer.vue';

const keyword = ref('');
const scenarioType = ref('');
const items = ref<any[]>([]);
const drawerVisible = ref(false);
const selected = ref<any>(null);

const load = async () => {
  const resp = await api.listHistory({ keyword: keyword.value, scenarioType: scenarioType.value });
  items.value = resp.data.data.items;
};

const onRowClick = (row: any) => {
  selected.value = row;
  drawerVisible.value = true;
};

onMounted(load);
</script>
