<template>
  <div class="holiday-parse-view">
    <!-- 页面标题和说明 -->
    <div class="parse-header">
      <div class="header-title-section">
        <h2>假期解析</h2>
        <p>输入国务院假期通知 URL，自动解析并保存假期数据</p>
      </div>
      <div class="header-actions">
        <router-link to="/calendar" class="calendar-link">
          <el-button type="text" icon="Calendar">刷新月历视图</el-button>
        </router-link>
      </div>
    </div>

    <!-- 集成 HolidayParser 组件 -->
    <el-card class="parser-card">
      <template #header>
        <span>假期解析</span>
      </template>
      <HolidayParser @parse-success="handleParseSuccess" />
    </el-card>

    <!-- 解析成功后的提示 -->
    <el-alert
      v-if="showRefreshTip"
      title="提示"
      type="success"
      :description="`假期数据已解析成功！可以点击上方&quot;刷新月历视图&quot;按钮查看更新后的日历。`"
      :closable="true"
      @close="showRefreshTip = false"
      class="refresh-tip"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import HolidayParser from '@/components/holiday/HolidayParser.vue'

const showRefreshTip = ref(false)

/**
 * 处理 HolidayParser 组件的解析成功事件
 */
const handleParseSuccess = () => {
  showRefreshTip.value = true
}
</script>

<style scoped>
.holiday-parse-view {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.parse-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
}

.header-title-section h2 {
  font-size: 24px;
  margin: 0 0 10px 0;
}

.header-title-section p {
  color: #666;
  margin: 0;
  font-size: 14px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.calendar-link {
  text-decoration: none;
}

.parser-card {
  margin-bottom: 20px;
}

.refresh-tip {
  margin-bottom: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .holiday-parse-view {
    padding: 10px;
  }

  .parse-header {
    flex-direction: column;
    gap: 15px;
  }

  .header-actions {
    width: 100%;
  }

  .calendar-link :deep(.el-button) {
    width: 100%;
  }
}
</style>
