<template>
  <MainLayout>
    <div class="page">
      <h2>AI配队推荐</h2>
      <div class="card">
        <el-form inline>
          <el-form-item label="赛季剧本">
            <el-select v-model="scriptCode" style="width:220px">
              <el-option v-for="s in scripts" :key="s.scriptCode" :label="s.scriptName" :value="s.scriptCode" />
            </el-select>
          </el-form-item>
          <el-form-item label="场景">
            <el-select v-model="scenarioType" style="width:140px">
              <el-option label="开荒" value="OPENING" />
              <el-option label="打架" value="PVP" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="preferHighRedStars">优先使用高红度武将</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="generate">开始配队</el-button>
          </el-form-item>
        </el-form>
      </div>
      <RecommendationResultCard :text="streamText" />
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import MainLayout from '../../layouts/MainLayout.vue';
import RecommendationResultCard from '../../components/recommendation/RecommendationResultCard.vue';
import { api } from '../../api';
import { openRecommendationStream } from '../../api/recommendationStream';

const scripts = ref<any[]>([]);
const scriptCode = ref('S1');
const scenarioType = ref<'OPENING' | 'PVP'>('OPENING');
const streamText = ref('');
const preferHighRedStars = ref(false);

onMounted(async () => {
  scripts.value = (await api.listScripts()).data.data.items;
  if (scripts.value.length > 0) scriptCode.value = scripts.value[0].scriptCode;
});

const generate = async () => {
  streamText.value = '';
  const resp = await api.createRecommendation({
    scriptCode: scriptCode.value,
    scenarioType: scenarioType.value,
    preferHighRedStars: preferHighRedStars.value,
  });
  const streamPath = resp.data.data.streamPath;
  const source = openRecommendationStream(streamPath, (event, data) => {
    if (event === 'chunk' || event === 'meta') streamText.value += data;
    if (event === 'done') source.close();
  });
};
</script>
