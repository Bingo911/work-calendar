<template>
  <div v-if="loading" class="loading-overlay" v-loading="true" element-loading-text="加载中...">
    <div class="loading-content" />
  </div>
</template>

<script setup lang="ts">
defineProps<{
  loading: boolean
}>()
</script>

<style scoped>
.loading-overlay {
  position: absolute;
  inset: 0;
  z-index: 100;
  background-color: rgba(255, 255, 255, 0.7);
  min-height: 100px;
}

.loading-content {
  width: 100%;
  height: 100%;
  min-height: 100px;
}
</style>
