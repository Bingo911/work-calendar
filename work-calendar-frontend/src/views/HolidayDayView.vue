<template>
  <div class="holiday-day-view">
    <div class="view-header">
      <h2>节假日管理</h2>
      <div class="header-actions">
        <el-button @click="importVisible = true">
          <el-icon><Upload /></el-icon>导入
        </el-button>
        <HolidayDayExport :data="exportData" />
      </div>
    </div>

    <!-- 节假日列表（含新增、编辑、删除） -->
    <HolidayDayList ref="listRef" @list-updated="onListUpdated" />

    <!-- 批量导入对话框 -->
    <HolidayDayImport
      v-model="importVisible"
      @imported="handleImported"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Upload } from '@element-plus/icons-vue'
import HolidayDayList from '@/components/holiday-day/HolidayDayList.vue'
import HolidayDayImport from '@/components/holiday-day/HolidayDayImport.vue'
import HolidayDayExport from '@/components/holiday-day/HolidayDayExport.vue'
import type { HolidayDay } from '@/types/holiday-day'

const listRef = ref<InstanceType<typeof HolidayDayList>>()
const importVisible = ref(false)

// 当前列表数据（用于导出）
const exportData = ref<HolidayDay[]>([])

// 列表数据更新时同步到 exportData
const onListUpdated = (data: HolidayDay[]) => {
  exportData.value = data
}

// 导入完成后刷新列表
const handleImported = () => {
  listRef.value?.fetchList()
}
</script>

<style scoped>
.holiday-day-view {
  max-width: 1400px;
  margin: 0 auto;
}

.view-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.view-header h2 {
  font-size: 24px;
  margin: 0;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

@media (max-width: 480px) {
  .view-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
