<template>
  <div>
    <!-- 表单对话框 -->
    <el-dialog
      :model-value="modelValue"
      :title="isEditMode ? '编辑节假日' : '新增节假日'"
      width="600px"
      :before-close="handleClose"
      @update:model-value="updateModelValue"
    >
      <!-- 表单 -->
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="form-container"
      >
        <!-- 年份字段 -->
        <el-form-item label="年份" prop="year" required>
          <el-input-number
            v-model="formData.year"
            :min="2000"
            :max="2100"
            :step="1"
            placeholder="请输入年份(2000-2100)"
            class="full-width"
            controls-position="right"
          />
        </el-form-item>

        <!-- 节日名称字段 -->
        <el-form-item label="节日名称" prop="holidayName" required>
          <el-input
            v-model="formData.holidayName"
            placeholder="请输入节日名称"
            class="full-width"
          />
        </el-form-item>

        <!-- 日期字段 -->
        <el-form-item label="日期" prop="holidayDate" required>
          <el-date-picker
            v-model="formData.holidayDate"
            type="date"
            placeholder="请选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            class="full-width"
          />
        </el-form-item>

        <!-- 是否休息日字段 -->
        <el-form-item label="是否休息日" prop="isOffDay" required>
          <el-radio-group v-model="formData.isOffDay" class="radio-group">
            <el-radio :label="true">是</el-radio>
            <el-radio :label="false">否（补班）</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 来源URL字段（可选） -->
        <el-form-item label="来源URL" prop="sourceUrl">
          <el-input
            v-model="formData.sourceUrl"
            type="textarea"
            :rows="3"
            placeholder="请输入来源URL（可选）"
            class="full-width"
          />
        </el-form-item>
      </el-form>

      <!-- 对话框底部按钮 -->
      <template #footer>
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEditMode ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { ElMessage, ElForm } from 'element-plus'
import { createFormRules } from '@/utils/validator'
import { useHolidayDay } from '@/composables/useHolidayDay'
import type { HolidayDay } from '@/types/holiday-day'

// Props 定义
interface Props {
  modelValue: boolean
  editingItem?: HolidayDay
}

// Emits 定义
interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'submit', data: HolidayDay | Omit<HolidayDay, 'id' | 'gmtCreate' | 'gmtModified'>): void
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false
})

const emit = defineEmits<Emits>()

// 组件实例
const formRef = ref<InstanceType<typeof ElForm>>()

// 表单验证规则
const formRules = createFormRules()

// 表单数据
const formData = reactive<Partial<HolidayDay>>({
  year: undefined,
  holidayName: '',
  holidayDate: '',
  isOffDay: true,
  sourceUrl: ''
})

// 提交加载状态
const submitting = ref(false)

// 使用holiday day composable
const { create, update } = useHolidayDay()

// 判断是否是编辑模式
const isEditMode = computed(() => !!props.editingItem?.id)

// 监听对话框打开/关闭和编辑项变化
watch(
  () => props.modelValue,
  (newVal) => {
    if (newVal) {
      // 打开对话框时，重置或预填数据
      resetForm()
      if (props.editingItem) {
        // 编辑模式：预填充数据
        Object.assign(formData, {
          id: props.editingItem.id,
          year: props.editingItem.year,
          holidayName: props.editingItem.holidayName,
          holidayDate: props.editingItem.holidayDate,
          isOffDay: props.editingItem.isOffDay,
          sourceUrl: props.editingItem.sourceUrl || ''
        })
      }
    } else {
      // 对话框关闭时清空表单
      resetForm()
    }
  }
)

// 重置表单
function resetForm() {
  formRef.value?.clearValidate()
  Object.assign(formData, {
    year: undefined,
    holidayName: '',
    holidayDate: '',
    isOffDay: true,
    sourceUrl: ''
  })
}

// 关闭对话框
function handleClose() {
  emit('update:modelValue', false)
  resetForm()
}

// 提交表单
async function handleSubmit() {
  // 触发表单验证
  try {
    await formRef.value?.validate()
  } catch {
    ElMessage.error('请填写必填字段')
    return
  }

  submitting.value = true
  try {
    if (isEditMode.value) {
      // 编辑模式：调用 update
      const updateData = {
        id: props.editingItem!.id,
        year: formData.year as number,
        holidayName: formData.holidayName as string,
        holidayDate: formData.holidayDate as string,
        isOffDay: formData.isOffDay as boolean,
        sourceUrl: formData.sourceUrl || undefined,
        gmtCreate: props.editingItem?.gmtCreate,
        gmtModified: props.editingItem?.gmtModified
      } as HolidayDay

      await update(updateData)
      emit('submit', updateData)
    } else {
      // 新增模式：调用 create
      const createData = {
        year: formData.year as number,
        holidayName: formData.holidayName as string,
        holidayDate: formData.holidayDate as string,
        isOffDay: formData.isOffDay as boolean,
        sourceUrl: formData.sourceUrl || undefined
      } as Omit<HolidayDay, 'id' | 'gmtCreate' | 'gmtModified'>

      const id = await create(createData)
      // 提交时传递完整数据（包含返回的id）
      emit('submit', {
        ...createData,
        id
      })
    }

    // 成功后关闭对话框
    handleClose()
  } catch (error: any) {
    // 错误信息已由 composable 中的 ElMessage 显示
    // 这里只需记录或额外处理
    console.error('表单提交失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.form-container {
  padding: 20px 0;
}

/* 全宽输入框 */
.full-width {
  width: 100%;
}

/* 单选按钮组 */
.radio-group {
  display: flex;
  gap: 20px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  :deep(.el-dialog) {
    width: 90% !important;
  }

  :deep(.el-form-item__label) {
    width: 80px;
  }

  .radio-group {
    gap: 16px;
  }
}

@media (max-width: 480px) {
  :deep(.el-dialog) {
    width: 95% !important;
  }

  :deep(.el-form-item__label) {
    width: 70px;
    font-size: 12px;
  }

  :deep(.el-form-item__content) {
    margin-left: 0;
  }

  :deep(.el-form-item) {
    display: flex;
    flex-direction: column;
  }

  :deep(.el-form-item__content) {
    line-height: 1;
    margin-top: 8px;
  }

  .radio-group {
    gap: 12px;
  }
}
</style>
