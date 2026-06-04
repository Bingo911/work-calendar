<template>
  <div class="calendar-view">
    <!-- 页面标题 -->
    <div class="calendar-view__header">
      <h1 class="calendar-view__title">月历查询</h1>
      <p class="calendar-view__subtitle">查看指定年月的工作日历</p>
    </div>

    <!-- 月历头部控制条 -->
    <CalendarHeader
      :year="currentYear"
      :month="currentMonth"
      @prev="goToPreviousMonth"
      @next="goToNextMonth"
      @today="goToCurrentMonth"
      @change="onMonthChange"
    />

    <!-- 当前年月显示 -->
    <div class="calendar-view__current-month">
      <span>{{ currentYear }} 年 {{ String(currentMonth).padStart(2, '0') }} 月</span>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="calendar-view__loading">
      <el-spin description="加载月历数据中..."></el-spin>
    </div>

    <!-- 日历网格 -->
    <template v-else-if="calendarData.length > 0">
      <CalendarGrid
        :year="currentYear"
        :month="currentMonth"
        :days="calendarData"
      />
    </template>

    <!-- 数据为空提示 -->
    <div v-else class="calendar-view__empty">
      <el-empty description="暂无月历数据，请重试"></el-empty>
      <el-button @click="retryFetch" type="primary" class="retry-btn">重新加载</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useCalendar } from '@/composables/useCalendar'
import CalendarHeader from '@/components/calendar/CalendarHeader.vue'
import CalendarGrid from '@/components/calendar/CalendarGrid.vue'

const {
  loading,
  calendarData,
  currentYear,
  currentMonth,
  fetchCalendar,
  goToPreviousMonth,
  goToNextMonth,
  goToCurrentMonth
} = useCalendar()

// 处理月份选择器的变化
const onMonthChange = (year: number, month: number) => {
  fetchCalendar(year, month)
}

// 重试获取数据
const retryFetch = () => {
  fetchCalendar(currentYear.value, currentMonth.value)
}

// 页面初始化时获取当前月的数据
onMounted(() => {
  fetchCalendar(currentYear.value, currentMonth.value)
})
</script>

<style scoped>
.calendar-view {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.calendar-view__header {
  margin-bottom: 24px;
}

.calendar-view__title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  color: #303133;
}

.calendar-view__subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.calendar-view__current-month {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  padding: 12px 16px;
  margin-bottom: 16px;
  background-color: #ffffff;
  border-left: 3px solid #409eff;
  border-radius: 4px;
}

.calendar-view__loading {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
  background-color: #ffffff;
  border-radius: 4px;
}

.calendar-view__empty {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 300px;
  background-color: #ffffff;
  border-radius: 4px;
  padding: 40px 20px;
}

.retry-btn {
  margin-top: 16px;
}

/* 响应式布局 - 平板 */
@media (max-width: 768px) {
  .calendar-view {
    padding: 12px;
  }

  .calendar-view__title {
    font-size: 24px;
  }
}

/* 响应式布局 - 手机 */
@media (max-width: 480px) {
  .calendar-view {
    padding: 8px;
  }

  .calendar-view__title {
    font-size: 20px;
  }

  .calendar-view__subtitle {
    font-size: 12px;
  }

  .calendar-view__current-month {
    font-size: 14px;
    padding: 10px 12px;
  }
}
</style>
