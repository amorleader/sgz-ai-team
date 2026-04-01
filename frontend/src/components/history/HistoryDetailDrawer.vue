<template>
  <el-drawer :model-value="visible" title="历史详情" size="40%" @close="$emit('close')">
    <pre style="white-space:pre-wrap;">{{ JSON.stringify(item, null, 2) }}</pre>
  </el-drawer>
</template>

<script setup lang="ts">
defineProps<{ visible: boolean; item: any }>();
defineEmits(['close']);
</script>
