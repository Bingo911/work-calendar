<template>
  <div class="calendar-day" :class="dayClasses">
    <!-- 今天高亮边框 -->
    <div class="day-number">{{ day.dayOfMonth }}</div>
    <div class="day-of-week">{{ day.dayOfWeek }}</div>

    <!-- 节假日名称（holidayName != null && workday == false） -->
    <div v-if="isHoliday" class="holiday-name">{{ day.holidayName }}</div>

    <!-- 补班标签（workday == true && holidayName != null） -->
    <div v-if="isWorkdayWithHoliday" class="makeup-tag">补班</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { CalendarDay } from '@/types/calendar'

const props = withDefaults(
  defineProps<{
    day: CalendarDay
    isCurrentMonth?: boolean
  }>(),
  {
    isCurrentMonth: true,
  }
)

// 今天
const today = new Date()
const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
const isToday = computed(() => props.day.date === todayStr)

// 节假日：workday=false, holidayName!=null
const isHoliday = computed(() => !props.day.workday && props.day.holidayName !== null)

// 补班日：workday=true, holidayName!=null
const isWorkdayWithHoliday = computed(() => props.day.workday && props.day.holidayName !== null)

// 周末/休息日：workday=false, holidayName=null
const isWeekend = computed(() => !props.day.workday && props.day.holidayName === null)

const dayClasses = computed(() => ({
  'is-today': isToday.value,
  'is-holiday': isHoliday.value,
  'is-weekend': isWeekend.value,
  'is-makeup': isWorkdayWithHoliday.value,
  'is-other-month': !props.isCurrentMonth,
}))
</script>

<style scoped>
.calendar-day {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80px;
  padding: 6px 4px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #ffffff;
  cursor: default;
  box-sizing: border-box;
  overflow: hidden;
}

/* 工作日：白色背景（默认，无需额外样式） */

/* 周末/休息日：浅灰蓝背景 */
.calendar-day.is-weekend {
  background-color: #f0f4f8;
}

/* 节假日：浅绿背景 */
.calendar-day.is-holiday {
  background-color: #f0f9eb;
}

/* 补班日：白色背景（与工作日相同，通过标签区分） */
.calendar-day.is-makeup {
  background-color: #ffffff;
}

/* 今天：蓝色边框高亮 */
.calendar-day.is-today {
  border: 2px solid #409eff;
}

/* 非当月日期：字色变淡 */
.calendar-day.is-other-month {
  opacity: 0.4;
}

.day-number {
  font-size: 20px;
  font-weight: 600;
  line-height: 1.2;
  color: #303133;
}

.calendar-day.is-other-month .day-number {
  color: #909399;
}

.day-of-week {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
}

.holiday-name {
  font-size: 11px;
  color: #67c23a;
  margin-top: 4px;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

/* 补班标签：橙色小标签 */
.makeup-tag {
  position: absolute;
  top: 4px;
  right: 4px;
  padding: 1px 4px;
  font-size: 10px;
  color: #ffffff;
  background-color: #e6a23c;
  border-radius: 3px;
  line-height: 1.4;
}
</style>
