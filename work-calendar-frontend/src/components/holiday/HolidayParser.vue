<template>
  <div class="holiday-parser">
    <!-- 输入区域 -->
    <div class="parser-input-section">
      <div class="input-wrapper">
        <label>假期说明文本</label>
        <el-input
          v-model="description"
          type="textarea"
          :rows="4"
          placeholder="输入假期说明文本，如：2024年春节假期（1月29日至2月6日）"
          class="description-input"
        />
      </div>

      <div class="button-group">
        <el-button type="primary" @click="handleParse" :loading="loading">
          解析
        </el-button>
        <el-button @click="handleRefresh">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 帮助提示 -->
    <div class="help-section">
      <el-alert
        title="说明"
        description="请输入国务院假期通知中的假期说明文本，如：2024年春节假期、2024年清明节假期 等"
        type="info"
        :closable="false"
      />
    </div>

    <!-- 加载状态 -->
    <el-spin v-if="loading" description="解析中..." />

    <!-- 解析结果 -->
    <div v-else-if="parseResult" class="parse-result">
      <!-- 成功结果 -->
      <div v-if="parseResult.status === 'SUCCESS'" class="result-success">
        <el-result
          icon="success"
          title="解析成功"
          :sub-title="`共解析 ${parseResult.dayCount} 条假期数据`"
        >
          <template #extra>
            <el-button @click="handleCloseResult">关闭</el-button>
            <el-button type="primary" @click="handleRefresh">重新解析</el-button>
          </template>
        </el-result>

        <!-- 假期明细表格 -->
        <el-table
          :data="parseResult.days"
          stripe
          style="width: 100%; margin-top: 20px"
          max-height="400"
        >
          <el-table-column prop="holidayName" label="节日名称" />
          <el-table-column prop="holidayDate" label="日期" width="120" />
          <el-table-column label="类型" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.isOffDay ? 'success' : 'info'">
                {{ row.isOffDay ? '休息日' : '补班' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 失败结果 -->
      <div v-else class="result-failure">
        <el-result
          icon="error"
          title="解析失败"
          :sub-title="parseResult.message || '未知错误'"
        >
          <template #extra>
            <el-button @click="handleCloseResult">关闭</el-button>
            <el-button type="primary" @click="handleRefresh">重新解析</el-button>
          </template>
        </el-result>
      </div>
    </div>

    <!-- 错误消息 -->
    <div v-if="errorMessage" class="error-message">
      <el-alert :title="errorMessage" type="error" :closable="true" @close="errorMessage = ''" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { holidayApi } from '@/api/holiday'
import type { ParseResponse } from '@/types/holiday'

interface Props {
  description?: string
}

const props = withDefaults(defineProps<Props>(), {
  description: ''
})

const loading = ref(false)
const parseResult = ref<ParseResponse | null>(null)
const errorMessage = ref('')
const description = ref(props.description)

const emit = defineEmits<{
  'parse-success': [result: ParseResponse]
}>()

/**
 * 解析假期说明文本
 */
const handleParse = async () => {
  // 清除之前的错误信息
  errorMessage.value = ''

  // 验证输入
  if (!description.value.trim()) {
    ElMessage.warning('请输入假期说明文本')
    return
  }

  loading.value = true
  try {
    // 这里需要调用解析 API
    // 根据后端 API 接口，需要从文本中提取年份
    // 假设文本格式如：2024年春节假期
    const yearMatch = description.value.match(/(\d{4})年/)
    const year = yearMatch ? parseInt(yearMatch[1]) : new Date().getFullYear()

    parseResult.value = await holidayApi.parseHoliday({
      url: description.value,
      year: year
    })

    if (parseResult.value.status === 'SUCCESS') {
      ElMessage.success(`成功解析 ${parseResult.value.dayCount} 条假期数据`)
      // 触发父组件的 parse-success 事件
      emit('parse-success', parseResult.value)
    } else {
      errorMessage.value = parseResult.value.message || '解析失败'
    }
  } catch (error: any) {
    errorMessage.value = error.message || '解析过程中出现错误'
    ElMessage.error(errorMessage.value)
  } finally {
    loading.value = false
  }
}

/**
 * 刷新和重置
 */
const handleRefresh = () => {
  description.value = ''
  parseResult.value = null
  errorMessage.value = ''
}

/**
 * 关闭结果显示
 */
const handleCloseResult = () => {
  parseResult.value = null
}
</script>

<style scoped>
.holiday-parser {
  padding: 20px;
  max-width: 800px;
}

.parser-input-section {
  margin-bottom: 20px;
}

.input-wrapper {
  margin-bottom: 16px;
}

.input-wrapper label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
}

.description-input {
  font-family: 'Courier New', monospace;
}

.button-group {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

.button-group :deep(.el-button) {
  flex: 1;
}

.help-section {
  margin-bottom: 20px;
}

.parse-result {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  margin-top: 20px;
}

.result-success,
.result-failure {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 4px;
}

.error-message {
  margin-top: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .holiday-parser {
    padding: 10px;
  }

  .button-group {
    flex-direction: column;
  }

  .button-group :deep(.el-button) {
    width: 100%;
  }
}
</style>
