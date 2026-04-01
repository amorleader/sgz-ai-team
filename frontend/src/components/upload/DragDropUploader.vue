<template>
  <el-upload
    drag
    multiple
    :auto-upload="false"
    :file-list="fileList"
    :on-change="onChange"
    :show-file-list="true"
  >
    <el-icon><UploadFilled /></el-icon>
    <div class="el-upload__text">拖拽截图到此或点击上传</div>
  </el-upload>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { UploadFilled } from '@element-plus/icons-vue';

const fileList = ref<any[]>([]);
const emit = defineEmits<{ (e: 'change', files: File[]): void }>();

const onChange = (_: any, files: any[]) => {
  fileList.value = files;
  emit('change', files.map((item) => item.raw as File).filter(Boolean));
};
</script>
