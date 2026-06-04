<template>
  <el-dialog
    :model-value="modelValue"
    title="批量导入节假日"
    width="560px"
    :close-on-click-modal="false"
    @update:model-value="(v: boolean) => emit('update:modelValue', v)"
    @close="handleClose"
  >
    <div class="import-container">
      <!-- 下载模板 -->
      <div class="section">
        <p class="section-title">第一步：下载模板</p>
        <el-button :loading="templateLoading" @click="handleDownloadTemplate">
          <el-icon><Download /></el-icon>下载导入模板
        </el-button>
      </div>

      <!-- 上传文件 -->
      <div class="section">
        <p class="section-title">第二步：选择文件（仅支持 .xlsx，最大 10MB）</p>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :on-change="handleFileChange"
          :before-upload="() => false"
          accept=".xlsx"
          :limit="1"
          :on-exceed="handleExceed"
          drag
          action="#"
          class="upload-area"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            拖拽文件到此处，或 <em>点击选择文件</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">仅支持 .xlsx 文件，大小不超过 10MB</div>
          </template>
        </el-upload>

        <div v-if="selectedFile" class="file-info">
          <el-icon><Document /></el-icon>
          <span>{{ selectedFile.name }}</span>
          <el-button link type="danger" size="small" @click="clearFile">移除</el-button>
        </div>
      </div>

      <!-- 导入结果 -->
      <div v-if="importResult" class="section">
        <p class="section-title">导入结果</p>
        <el-result
          :icon="importResult.failCount === 0 ? 'success' : 'warning'"
          :title="importResult.failCount === 0 ? '导入完成' : '导入完成（部分失败）'"
          :sub-title="`成功：${importResult.successCount} 条，失败：${importResult.failCount} 条`"
        />
        <div v-if="importResult.errors.length > 0" class="error-list">
          <p class="error-list-title">错误详情：</p>
          <ul>
            <li v-for="(err, idx) in importResult.errors" :key="idx" class="error-item">
              {{ err }}
            </li>
          </ul>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button
        v-if="importResult"
        type="primary"
        @click="handleRefresh"
      >
        刷新列表
      </el-button>
      <el-button
        v-else
        type="primary"
        :loading="importing"
        :disabled="!selectedFile"
        @click="handleImport"
      >
        开始导入
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, UploadFilled, Document } from '@element-plus/icons-vue'
import { holidayDayApi } from '@/api/holiday-day'
import { downloadBlob } from '@/utils/excel'
import type { ImportResult } from '@/types/holiday-day'

const props = defineProps<{ modelValue: boolean }>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'imported'): void
}>()

const uploadRef = ref()
const selectedFile = ref<File | null>(null)
const templateLoading = ref(false)
const importing = ref(false)
const importResult = ref<ImportResult | null>(null)

// 下载模板
const handleDownloadTemplate = async () => {
  templateLoading.value = true
  try {
    const blob = await holidayDayApi.downloadTemplate()
    downloadBlob(blob, '节假日导入模板.xlsx')
    ElMessage.success('模板下载成功')
  } catch (error: any) {
    ElMessage.error(error.message || '下载模板失败')
  } finally {
    templateLoading.value = false
  }
}

// 文件选择变化
const handleFileChange = (file: any) => {
  const rawFile: File = file.raw
  // 校验文件类型
  if (!rawFile.name.endsWith('.xlsx')) {
    ElMessage.error('只支持 .xlsx 格式文件')
    uploadRef.value?.clearFiles()
    return
  }
  // 校验文件大小（10MB）
  if (rawFile.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    uploadRef.value?.clearFiles()
    return
  }
  selectedFile.value = rawFile
  importResult.value = null
}

// 超出文件数量限制
const handleExceed = () => {
  ElMessage.warning('一次只能选择一个文件，请先移除已选文件')
}

// 清除选择的文件
const clearFile = () => {
  selectedFile.value = null
  uploadRef.value?.clearFiles()
}

// 执行导入
const handleImport = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  importing.value = true
  try {
    const result = await holidayDayApi.importFile(selectedFile.value)
    importResult.value = result
    if (result.failCount === 0) {
      ElMessage.success(`导入成功，共 ${result.successCount} 条记录`)
    } else {
      ElMessage.warning(`导入完成，成功 ${result.successCount} 条，失败 ${result.failCount} 条`)
    }
    clearFile()
  } catch (error: any) {
    ElMessage.error(error.message || '导入失败，请检查文件格式')
  } finally {
    importing.value = false
  }
}

// 导入后刷新列表
const handleRefresh = () => {
  emit('imported')
  handleClose()
}

// 关闭对话框
const handleClose = () => {
  clearFile()
  importResult.value = null
  emit('update:modelValue', false)
}
</script>

<style scoped>
.import-container {
  padding: 4px 0;
}

.section {
  margin-bottom: 24px;
}

.section-title {
  font-weight: 500;
  color: #303133;
  margin: 0 0 12px 0;
}

.upload-area {
  width: 100%;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding: 8px 12px;
  background: #f0f9eb;
  border-radius: 4px;
  color: #67c23a;
  font-size: 14px;
}

.file-info span {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.error-list {
  background: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 4px;
  padding: 12px;
  max-height: 200px;
  overflow-y: auto;
}

.error-list-title {
  margin: 0 0 8px 0;
  font-weight: 500;
  color: #f56c6c;
  font-size: 13px;
}

.error-item {
  color: #606266;
  font-size: 13px;
  line-height: 1.6;
}
</style>
