<template>
  <div class="holiday-day-list">
    <!-- 筛选和搜索栏 -->
    <el-card class="filter-card">
      <div class="filter-controls">
        <!-- 年份筛选 -->
        <div class="filter-item">
          <span class="filter-label">年份：</span>
          <el-input-number
            v-model="filterForm.year"
            :min="2000"
            :max="2100"
            :step="1"
            placeholder="选择年份"
            controls-position="right"
            class="filter-input"
          />
        </div>

        <!-- 日期范围筛选 -->
        <div class="filter-item">
          <span class="filter-label">日期范围：</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            class="filter-input"
          />
        </div>

        <!-- 搜索框 -->
        <div class="filter-item">
          <span class="filter-label">搜索：</span>
          <el-input
            v-model="filterForm.searchText"
            placeholder="按节日名称搜索"
            clearable
            class="filter-input"
          />
        </div>

        <!-- 操作按钮 -->
        <div class="filter-buttons">
          <el-button type="primary" @click="applyFilters">筛选</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>
    </el-card>

    <!-- 工具栏：新增、批量删除、按年份删除 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增
        </el-button>
        <el-button
          v-if="selectedIds.length > 0"
          type="danger"
          @click="handleBatchDelete"
        >
          <el-icon><Delete /></el-icon>删除选中 ({{ selectedIds.length }})
        </el-button>
        <el-button
          v-if="filterForm.year"
          type="warning"
          plain
          @click="handleDeleteByYear"
        >
          删除 {{ filterForm.year }} 年全部数据
        </el-button>
      </div>

      <!-- 排序控制 -->
      <div class="toolbar-right">
        <span class="sort-label">排序：</span>
        <el-select v-model="sortBy" style="width: 120px" @change="handleSortChange">
          <el-option label="按日期" value="date" />
          <el-option label="按节日名称" value="name" />
        </el-select>
        <el-select v-model="sortOrder" style="width: 90px" @change="handleSortChange">
          <el-option label="升序" value="asc" />
          <el-option label="降序" value="desc" />
        </el-select>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <!-- 列表展示 -->
    <el-card v-else class="list-card">
      <!-- 暂无数据提示 -->
      <el-empty v-if="displayList.length === 0" description="暂无数据" />

      <!-- 数据列表 -->
      <el-table
        v-else
        :data="paginatedList"
        stripe
        class="holiday-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="year" label="年份" width="100" />
        <el-table-column prop="holidayName" label="节日名称" min-width="120" show-overflow-tooltip />
        <el-table-column prop="holidayDate" label="日期" width="120" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isOffDay ? 'success' : 'info'">
              {{ row.isOffDay ? '休息日' : '补班' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceUrl" label="来源 URL" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div v-if="displayList.length > 0" class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="displayList.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑表单对话框 -->
    <HolidayDayForm
      v-model="formVisible"
      :editing-item="editingItem ?? undefined"
      @submit="handleFormSubmit"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Loading } from '@element-plus/icons-vue'
import { useHolidayDay } from '@/composables/useHolidayDay'
import HolidayDayForm from './HolidayDayForm.vue'
import type { HolidayDay } from '@/types/holiday-day'

const {
  loading,
  list,
  fetchList,
  filterByYear,
  filterByDateRange,
  create,
  update,
  deleteById,
  batchDelete,
  deleteByYear
} = useHolidayDay()

const emit = defineEmits<{
  (e: 'listUpdated', data: HolidayDay[]): void
}>()

// 筛选表单数据
const filterForm = ref({
  year: null as number | null,
  searchText: '' as string
})

// 日期范围
const dateRange = ref<[string, string] | null>(null)

// 排序设置
const sortBy = ref<'date' | 'name'>('date')
const sortOrder = ref<'asc' | 'desc'>('asc')

// 分页设置
const currentPage = ref(1)
const pageSize = ref(20)

// 选中的行ID列表
const selectedIds = ref<number[]>([])

// 表单对话框控制
const formVisible = ref(false)
const editingItem = ref<HolidayDay | null>(null)

// 打开新增表单
const handleAdd = () => {
  editingItem.value = null
  formVisible.value = true
}

// 打开编辑表单
const handleEdit = (row: HolidayDay) => {
  editingItem.value = { ...row }
  formVisible.value = true
}

// 表单提交回调（Form 内部已处理 API 调用和列表刷新）
const handleFormSubmit = () => {
  // 列表已由 HolidayDayForm 内部的 create/update 刷新
}

// 单条删除
const handleDelete = (row: HolidayDay) => {
  ElMessageBox.confirm(
    `确定删除节假日「${row.holidayName}（${row.holidayDate}）」吗？`,
    '确认删除',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  )
    .then(async () => {
      await deleteById(row.id as number)
    })
    .catch(() => {})
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) return
  ElMessageBox.confirm(
    `确定删除选中的 ${selectedIds.value.length} 条记录吗？`,
    '批量删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  )
    .then(async () => {
      await batchDelete(selectedIds.value)
      selectedIds.value = []
    })
    .catch(() => {})
}

// 按年份删除
const handleDeleteByYear = () => {
  if (!filterForm.value.year) return
  const year = filterForm.value.year
  ElMessageBox.confirm(
    `确定删除 ${year} 年的所有节假日数据吗？此操作不可恢复！`,
    '按年份删除确认',
    {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  )
    .then(async () => {
      await deleteByYear(year)
    })
    .catch(() => {})
}

// 表格选择变化
const handleSelectionChange = (selection: HolidayDay[]) => {
  selectedIds.value = selection.map(item => item.id as number)
}

// 应用筛选条件
const applyFilters = async () => {
  currentPage.value = 1
  if (dateRange.value && dateRange.value.length === 2) {
    const [startDate, endDate] = dateRange.value
    await filterByDateRange(startDate, endDate)
  } else if (filterForm.value.year) {
    await filterByYear(filterForm.value.year)
  } else {
    await fetchList()
  }
}

// 重置筛选条件
const resetFilters = async () => {
  filterForm.value.year = null
  filterForm.value.searchText = ''
  dateRange.value = null
  currentPage.value = 1
  sortBy.value = 'date'
  sortOrder.value = 'asc'
  await fetchList()
}

// 根据搜索文本和排序条件过滤排序
const displayList = computed(() => {
  let result = [...list.value]

  if (filterForm.value.searchText) {
    const searchText = filterForm.value.searchText.toLowerCase()
    result = result.filter(item =>
      item.holidayName.toLowerCase().includes(searchText)
    )
  }

  result.sort((a, b) => {
    let cmp = 0
    if (sortBy.value === 'date') {
      cmp = a.holidayDate.localeCompare(b.holidayDate)
    } else {
      cmp = a.holidayName.localeCompare(b.holidayName, 'zh-CN')
    }
    return sortOrder.value === 'asc' ? cmp : -cmp
  })

  return result
})

// 分页后的数据
const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return displayList.value.slice(start, start + pageSize.value)
})

const handleSortChange = () => { currentPage.value = 1 }
const handleSizeChange = () => { currentPage.value = 1 }
const handleCurrentChange = () => {}

// 暴露 fetchList 给父组件调用，以及当前展示数据用于导出
defineExpose({ fetchList })

// 同步列表数据到父组件（用于导出）
watch(list, (newList) => {
  emit('listUpdated', newList)
})

onMounted(() => { fetchList() })
</script>

<style scoped>
.holiday-day-list {
  width: 100%;
}

/* 筛选卡片 */
.filter-card {
  margin-bottom: 16px;
}

.filter-controls {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-label {
  font-weight: 500;
  color: #606266;
  white-space: nowrap;
}

.filter-input {
  min-width: 150px;
}

.filter-buttons {
  display: flex;
  gap: 8px;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.toolbar-left {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.sort-label {
  color: #606266;
  white-space: nowrap;
  font-size: 14px;
}

/* 列表卡片 */
.list-card {
  margin-bottom: 20px;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 300px;
  color: #909399;
  gap: 12px;
}

/* 数据表格 */
.holiday-table {
  width: 100%;
}

/* 分页容器 */
.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .filter-controls {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-item {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-input {
    min-width: auto;
    width: 100%;
  }

  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }

  .toolbar-right {
    flex-wrap: wrap;
  }
}

@media (max-width: 480px) {
  :deep(.el-table) {
    font-size: 12px;
  }

  :deep(.el-table__cell) {
    padding: 8px 4px;
  }
}
</style>
