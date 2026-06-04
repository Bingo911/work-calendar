<template>
  <span>
    <el-button :loading="exporting" @click="handleExport">
      <el-icon><Download /></el-icon>导出
    </el-button>
  </span>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { exportToExcel } from '@/utils/excel'
import type { HolidayDay } from '@/types/holiday-day'

const props = defineProps<{
  /** 当前要导出的数据列表 */
  data: HolidayDay[]
}>()

const exporting = ref(false)

const handleExport = async () => {
  if (props.data.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  exporting.value = true
  try {
    // 转换数据，isOffDay 布尔值改为可读文字
    const exportData = props.data.map(item => ({
      year: item.year,
      holidayName: item.holidayName,
      holidayDate: item.holidayDate,
      isOffDay: item.isOffDay ? '是' : '否',
      sourceUrl: item.sourceUrl ?? ''
    }))

    exportToExcel(
      exportData,
      {
        year: '年份',
        holidayName: '节日名称',
        holidayDate: '日期',
        isOffDay: '是否休息日',
        sourceUrl: '来源URL'
      },
      '节假日明细'
    )

    ElMessage.success('导出成功')
  } catch (error: any) {
    ElMessage.error(error.message || '导出失败')
  } finally {
    exporting.value = false
  }
}
</script>
