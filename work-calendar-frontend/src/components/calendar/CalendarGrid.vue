<template>
  <div class="calendar-grid">
    <!-- 周标题行 -->
    <div class="calendar-grid__weekdays">
      <div class="weekday" v-for="day in weekDays" :key="day">{{ day }}</div>
    </div>

    <!-- 日期网格 -->
    <div class="calendar-grid__container">
      <!-- 月初空白单元格 -->
      <div
        v-for="i in firstDayOfWeek"
        :key="`empty-start-${i}`"
        class="calendar-grid__placeholder"
      />

      <!-- 当月日期 -->
      <CalendarDay
        v-for="day in days"
        :key="day.date"
        :day="day"
        :is-current-month="true"
      />

      <!-- 月末空白单元格 -->
      <div
        v-for="i in lastEmptyCells"
        :key="`empty-end-${i}`"
        class="calendar-grid__placeholder"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import CalendarDay from './CalendarDay.vue'
import type { CalendarDay as CalendarDayType } from '@/types/calendar'

const weekDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

const props = defineProps<{
  year: number
  month: number
  days: CalendarDayType[]
}>()

// 获取本月第一天是周几（1=周一, 7=周日）
const firstDayOfWeek = computed(() => {
  const firstDay = new Date(props.year, props.month - 1, 1)
  let dayOfWeek = firstDay.getDay() // 0=周日, 1=周一, ...
  // 转换为 1=周一, 7=周日
  dayOfWeek = dayOfWeek === 0 ? 7 : dayOfWeek
  return dayOfWeek - 1 // 空白单元格数（0-6）
})

// 计算月末需要的空白单元格数
const lastEmptyCells = computed(() => {
  const totalCells = firstDayOfWeek.value + props.days.length
  const remainder = totalCells % 7
  return remainder === 0 ? 0 : 7 - remainder
})
</script>

<style scoped>
.calendar-grid {
  display: flex;
  flex-direction: column;
  padding: 16px;
  background-color: #ffffff;
}

/* 周标题行 */
.calendar-grid__weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 2px solid #e4e7ed;
}

.weekday {
  text-align: center;
  font-weight: 600;
  font-size: 12px;
  color: #606266;
  padding: 4px 0;
}

/* 日期网格容器 */
.calendar-grid__container {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  auto-rows: minmax(80px, auto);
}

/* 占位符：月初月末空白单元格 */
.calendar-grid__placeholder {
  min-height: 80px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #fafafa;
  box-sizing: border-box;
}

/* 响应式布局 - 平板设备 */
@media (max-width: 768px) {
  .calendar-grid {
    padding: 12px;
  }

  .calendar-grid__container {
    gap: 6px;
    auto-rows: minmax(70px, auto);
  }

  .calendar-grid__placeholder {
    min-height: 70px;
  }
}

/* 响应式布局 - 移动设备 */
@media (max-width: 480px) {
  .calendar-grid {
    padding: 8px;
  }

  .calendar-grid__weekdays {
    gap: 4px;
    margin-bottom: 4px;
    padding-bottom: 4px;
  }

  .weekday {
    font-size: 10px;
  }

  .calendar-grid__container {
    gap: 4px;
    auto-rows: minmax(60px, auto);
  }

  .calendar-grid__placeholder {
    min-height: 60px;
  }
}
</style>
