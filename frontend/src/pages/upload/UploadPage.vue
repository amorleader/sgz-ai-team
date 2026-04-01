<template>
  <MainLayout>
    <div class="page">
      <h2>截图上传</h2>
      <el-row :gutter="16">
        <el-col :span="12">
          <div class="card">
            <h3>武将截图</h3>
            <DragDropUploader @change="(f) => heroFiles = f" />
            <el-button type="primary" @click="submit('HERO')">上传并识别武将</el-button>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="card">
            <h3>战法截图</h3>
            <DragDropUploader @change="(f) => tacticFiles = f" />
            <el-button type="success" @click="submit('TACTIC')">上传并识别战法</el-button>
          </div>
        </el-col>
      </el-row>
    </div>
  </MainLayout>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import MainLayout from '../../layouts/MainLayout.vue';
import DragDropUploader from '../../components/upload/DragDropUploader.vue';
import { api } from '../../api';

const heroFiles = ref<File[]>([]);
const tacticFiles = ref<File[]>([]);
const router = useRouter();

const submit = async (category: 'HERO' | 'TACTIC') => {
  const files = category === 'HERO' ? heroFiles.value : tacticFiles.value;
  if (!files.length) return;
  const form = new FormData();
  form.append('category', category);
  files.forEach((f) => form.append('files', f));
  const uploadResp = await api.uploadImages(form);
  const ids = uploadResp.data.data.items.map((x: any) => x.screenshotId);
  await api.startRecognition({ category, screenshotIds: ids });
  ElMessage.success('识别成功，已更新至资产库');
  if (category === 'HERO') {
    heroFiles.value = [];
  } else {
    tacticFiles.value = [];
  }
  router.push('/assets');
};
</script>
