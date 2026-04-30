<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import {
  getIndexBasicList,
  searchIndexBasic,
  getIndexBasicByMarket,
  getIndexBasicByCategory,
  type IndexBasic,
  type PageResult
} from '@/api/indexBasic'
import { formatCalDate } from '@/api/tradeCal'
import {
  Search,
  Refresh,
  Grid,
  OfficeBuilding,
  Files,
  Filter,
  TrendCharts,
  Calendar
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const keyword = ref('')
const selectedMarket = ref('')
const selectedCategory = ref('')

const indexList = ref<IndexBasic[]>([])
const total = ref(0)
const pages = ref(0)
const currentPage = ref(1)
const pageSize = ref(50)

// 下拉选项（从当前页数据提取，实际项目中可单独接口获取）
const marketOptions = computed(() => {
  const set = new Set<string>()
  indexList.value.forEach(item => { if (item.market) set.add(item.market) })
  return Array.from(set).sort()
})

const categoryOptions = computed(() => {
  const set = new Set<string>()
  indexList.value.forEach(item => { if (item.category) set.add(item.category) })
  return Array.from(set).sort()
})

// 统计
const stats = computed(() => {
  const list = indexList.value
  const totalCount = total.value
  const shCount = list.filter(d => d.market?.includes('上海') || d.market === 'SSE').length
  const szCount = list.filter(d => d.market?.includes('深圳') || d.market === 'SZSE').length
  const categories = new Set(list.map(d => d.category).filter(Boolean)).size
  return { totalCount, shCount, szCount, categories }
})

// 查询
const handleQuery = async () => {
  loading.value = true
  try {
    let res: PageResult<IndexBasic>
    if (keyword.value.trim()) {
      res = await searchIndexBasic(keyword.value.trim(), currentPage.value, pageSize.value)
    } else if (selectedMarket.value) {
      res = await getIndexBasicByMarket(selectedMarket.value, currentPage.value, pageSize.value)
    } else if (selectedCategory.value) {
      res = await getIndexBasicByCategory(selectedCategory.value, currentPage.value, pageSize.value)
    } else {
      res = await getIndexBasicList(currentPage.value, pageSize.value)
    }
    indexList.value = res.list
    total.value = res.total
    pages.value = res.pages
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  keyword.value = ''
  selectedMarket.value = ''
  selectedCategory.value = ''
  currentPage.value = 1
  pageSize.value = 50
  handleQuery()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
  handleQuery()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  handleQuery()
}

onMounted(() => {
  handleQuery()
})
</script>

<template>
  <div class="fintech-dashboard">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">指数基础信息</h1>
      <p class="page-subtitle">Market Indices & Benchmark Registry</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-indigo">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">指数总数</div>
            <div class="stat-value">{{ stats.totalCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-blue">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">上交所指数</div>
            <div class="stat-value">{{ stats.shCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-emerald">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">深交所指数</div>
            <div class="stat-value">{{ stats.szCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-purple">
            <el-icon><Files /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">指数类别数</div>
            <div class="stat-value">{{ stats.categories }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 查询与操作区域 -->
    <div class="fintech-panel search-panel">
      <el-form :inline="true" class="search-form" @submit.prevent>
        <el-form-item label="关键词">
          <el-input
            v-model="keyword"
            placeholder="输入代码 / 名称"
            clearable
            :prefix-icon="Search"
            @keyup.enter="handleQuery"
            class="fintech-input"
          />
        </el-form-item>
        <el-form-item label="市场类型">
          <el-select
            v-model="selectedMarket"
            placeholder="选择市场"
            clearable
            class="fintech-select-small"
            @change="handleQuery"
          >
            <el-option
              v-for="item in marketOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="指数类别">
          <el-select
            v-model="selectedCategory"
            placeholder="选择类别"
            clearable
            class="fintech-select-small"
            @change="handleQuery"
          >
            <el-option
              v-for="item in categoryOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item class="form-actions">
          <el-button type="primary" :icon="Search" @click="handleQuery" class="fintech-btn">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset" class="fintech-btn-plain">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格区域 -->
    <div class="fintech-panel table-panel" v-loading="loading">
      <div class="panel-header">
        <h2 class="panel-title">
          <el-icon class="mr-2"><TrendCharts /></el-icon>
          指数列表
        </h2>
        <div class="header-actions">
          <span v-if="pages > 0" class="page-info mr-4">共 {{ pages }} 页</span>
          <el-button plain size="small" @click="handleQuery" :icon="Refresh" class="refresh-action-btn">
            刷新数据
          </el-button>
        </div>
      </div>

      <el-table
        :data="indexList"
        style="width: 100%"
        class="fintech-table"
        :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600, borderBottom: '1px solid #e2e8f0' }"
        :row-style="{ transition: 'all 0.2s' }"
      >
        <el-table-column type="index" label="#" width="60" align="center" :index="(i: number) => i + 1 + (currentPage - 1) * pageSize" />

        <el-table-column label="指数 / 代码" min-width="220" sortable prop="tsCode">
          <template #default="{ row }">
            <div class="asset-cell">
              <span class="font-bold stock-name text-base">{{ row.name || '-' }}</span>
              <span class="mono-text text-muted mt-1">{{ row.tsCode }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="market" label="市场类型" min-width="120" sortable>
          <template #default="{ row }">
            <span class="market-badge badge-primary">{{ row.market || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="category" label="分类" min-width="120" sortable>
          <template #default="{ row }">
            <span class="market-badge badge-success">{{ row.category || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="publisher" label="发布方" min-width="180" sortable show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-secondary font-medium">{{ row.publisher || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="基点 / 基期" min-width="150" align="right" sortable prop="baseDate">
          <template #default="{ row }">
            <div class="asset-cell" style="align-items: flex-end;">
              <span class="mono-text font-bold text-slate-800">{{ row.basePoint?.toFixed(2) ?? '-' }}</span>
              <span class="mono-text text-tertiary mt-1">基期: {{ formatCalDate(row.baseDate) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="listDate" label="发布日期" min-width="140" align="right" sortable>
          <template #default="{ row }">
            <span class="mono-text text-secondary">
              {{ formatCalDate(row.listDate) }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="fintech-pagination"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Base Theme & Layout */
.fintech-dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 100%;
  padding: 24px 32px;
  background-color: #f8fafc; /* Very light cool gray */
  font-family: 'Inter', system-ui, -apple-system, sans-serif;
  color: #0f172a;
}

/* Header */
.page-header {
  margin-bottom: 4px;
}
.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #0f172a;
  margin: 0 0 4px 0;
  letter-spacing: -0.5px;
}
.page-subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

/* Stats Cards */
.stats-row {
  margin-bottom: 4px;
}
.fintech-stat-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}
.fintech-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05), 0 4px 6px -4px rgba(0, 0, 0, 0.05);
  border-color: #cbd5e1;
}

.stat-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}
.bg-indigo { background: linear-gradient(135deg, #6366f1, #4f46e5); }
.bg-blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.bg-emerald { background: linear-gradient(135deg, #10b981, #059669); }
.bg-purple { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

.stat-info {
  flex: 1;
}
.stat-label {
  font-size: 13px;
  font-weight: 500;
  color: #64748b;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1;
}

/* Panels */
.fintech-panel {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

/* Search Form */
.search-panel {
  padding-bottom: 2px;
}
.search-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #475569;
}
.fintech-input {
  width: 220px;
}
.fintech-select-small {
  width: 160px;
}

:deep(.el-input__wrapper), :deep(.el-select__wrapper) {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
  border-radius: 6px;
  transition: all 0.2s;
  background-color: #f8fafc;
}
:deep(.el-input__wrapper:hover), :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px #94a3b8 inset !important;
}
:deep(.el-input__wrapper.is-focus), :deep(.el-select__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6 inset, 0 0 0 3px rgba(59, 130, 246, 0.15) !important;
  background-color: #ffffff;
}

.fintech-btn {
  border-radius: 6px;
  font-weight: 500;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  transition: all 0.2s;
}
.fintech-btn-plain {
  border-radius: 6px;
  font-weight: 500;
}

/* Table Area */
.table-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow: hidden;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid #e2e8f0;
}
.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #0f172a;
  margin: 0;
  display: flex;
  align-items: center;
}
.mr-2 { margin-right: 8px; }
.mr-4 { margin-right: 16px; }

.header-actions {
  display: flex;
  align-items: center;
}
.page-info {
  font-size: 13px;
  color: #64748b;
}
.refresh-action-btn {
  border-radius: 6px;
}

/* Table Overrides */
:deep(.fintech-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f8fafc;
}
:deep(.fintech-table td.el-table__cell) {
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.fintech-table th.el-table__cell) {
  padding: 12px 0;
}
:deep(.fintech-table__inner-wrapper::before) {
  display: none; /* Remove bottom border of table */
}

/* Typography & Cells */
.asset-cell {
  display: flex;
  flex-direction: column;
  justify-content: center;
  line-height: 1.4;
}
.mt-1 { margin-top: 4px; }
.text-base { font-size: 14px; }
.text-slate-800 { color: #1e293b; }
.font-medium { font-weight: 500; }

.mono-text {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 13px;
}
.font-bold {
  font-weight: 600;
  color: #0f172a;
}
.stock-name {
  color: #1e293b;
}
.text-muted { color: #64748b; }
.text-secondary { color: #475569; }
.text-tertiary { color: #94a3b8; }

/* Custom Badges */
.market-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.5;
}
.badge-primary { background: #eff6ff; color: #2563eb; }
.badge-success { background: #ecfdf5; color: #059669; }
.badge-warning { background: #fff7ed; color: #ea580c; }
.badge-danger  { background: #fef2f2; color: #dc2626; }
.badge-info    { background: #f8fafc; color: #475569; }

/* Pagination */
.pagination-wrapper {
  padding: 16px 24px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #ffffff;
}
:deep(.fintech-pagination.el-pagination.is-background .el-pager li) {
  background-color: #f1f5f9 !important;
  color: #475569 !important;
  border-radius: 6px;
  font-weight: 500;
}
:deep(.fintech-pagination.el-pagination.is-background .el-pager li.is-active) {
  background-color: #3b82f6 !important;
  color: #ffffff !important;
}
:deep(.fintech-pagination.el-pagination.is-background .btn-prev),
:deep(.fintech-pagination.el-pagination.is-background .btn-next) {
  background-color: #f1f5f9 !important;
  border-radius: 6px;
}
:deep(.el-pagination__editor.el-input .el-input__wrapper) {
  border-radius: 6px;
}
</style>
