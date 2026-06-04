<template>
  <div class="calendar-header">
    <div class="calendar-header__left">
      <el-button @click="emit('today')" size="small">今天</el-button>
    </div>

    <div class="calendar-header__center">
      <el-button
        :icon="ArrowLeft"
        circle
        size="small"
        @click="emit('prev')"
      />
      <el-date-picker
        v-model="pickerValue"
        type="month"
        format="YYYY年M月"
        value-format="YYYY-MM"
        :clearable="false"
        size="small"
        class="calendar-header__picker"
        @change="onPickerChange"
      />
      <el-button
        :icon="ArrowRight"
        circle
        size="small"
        @click="emit('next')"
      />
    </div>

    <div class="calendar-header__right" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const props = defineProps<{
  year: number
  month: number
}>()

const emit = defineEmits<{
  prev: []
  next: []
  today: []
  change: [year: number, month: number]
}>()

// 将 year/month 转为 el-date-picker 所需的 "YYYY-MM" 格式
const pickerValue = computed({
  get() {
    const m = String(props.month).padStart(2, '0')
    return `${props.year}-${m}`
  },
  set(_val: string) {
    // 由 onPickerChange 处理，此处不需要额外操作
  }
})

function onPickerChange(val: string) {
  if (!val) return
  const [y, m] = val.split('-').map(Number)
  emit('change', y, m)
}
</script>

<style scoped>
.calendar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.calendar-header__left,
.calendar-header__right {
  flex: 1;
}

.calendar-header__right {
  /* 占位，让中间内容居中 */
}

.calendar-header__center {
  display: flex;
  align-items: center;
  gap: 8px;
}

.calendar-header__picker {
  width: 130px;
}
</style>
