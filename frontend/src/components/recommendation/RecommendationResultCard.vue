<template>
  <div class="card" style="margin-top:12px;">
    <h3>AI推荐结果</h3>
    <pre style="white-space:pre-wrap;line-height:1.6;">{{ text }}</pre>
  </div>
</template>

<script setup lang="ts">
defineProps<{ text: string }>();
</script>
