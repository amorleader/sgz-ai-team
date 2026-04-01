<template>
  <div class="card" style="margin-top:16px;">
    <h3>资产库管理</h3>
    <el-space>
      <el-input v-model="heroName" placeholder="新增武将" />
      <el-button @click="addHero">新增武将</el-button>
      <el-input v-model="tacticName" placeholder="新增战法" />
      <el-button @click="addTactic">新增战法</el-button>
    </el-space>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../../api';

const heroName = ref('');
const tacticName = ref('');

const addHero = async () => {
  if (!heroName.value) return;
  await api.upsertHeroes([{ heroName: heroName.value, redStarLevel: 0, faction: '未知' }]);
  heroName.value = '';
};

const addTactic = async () => {
  if (!tacticName.value) return;
  await api.upsertTactics([{ tacticName: tacticName.value, tacticType: '普通' }]);
  tacticName.value = '';
};
</script>
