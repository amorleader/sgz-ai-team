<template>
  <MainLayout>
    <div class="page">
      <h2>识别结果</h2>
      <el-row :gutter="16">
        <el-col :span="12"><div class="card"><h3>武将库</h3><el-table :data="heroes"><el-table-column prop="heroName" label="武将" /><el-table-column prop="redStarLevel" label="红度" /><el-table-column prop="faction" label="阵营" /></el-table></div></el-col>
        <el-col :span="12"><div class="card"><h3>战法库</h3><el-table :data="tactics"><el-table-column prop="tacticName" label="战法" /><el-table-column prop="tacticType" label="类型" /></el-table></div></el-col>
      </el-row>
      <RosterManagePage />
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import MainLayout from '../../layouts/MainLayout.vue';
import { api } from '../../api';
import RosterManagePage from './RosterManagePage.vue';

const heroes = ref<any[]>([]);
const tactics = ref<any[]>([]);

onMounted(async () => {
  heroes.value = (await api.listHeroes()).data.data.items;
  tactics.value = (await api.listTactics()).data.data.items;
});
</script>
