<template>
  <div>
    <el-menu mode="horizontal" :default-active="active">
      <el-menu-item index="/upload" @click="go('/upload')">截图上传</el-menu-item>
      <el-menu-item index="/recognition" @click="go('/recognition')">识别结果</el-menu-item>
      <el-menu-item index="/recommendation" @click="go('/recommendation')">AI配队</el-menu-item>
      <el-menu-item index="/history" @click="go('/history')">历史记录</el-menu-item>
    </el-menu>
    <div class="page"><slot /></div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();
const active = computed(() => route.path);
const go = (path: string) => router.push(path);
</script>
