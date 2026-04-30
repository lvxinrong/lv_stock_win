<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import {
  getStockBasicList,
  searchStockBasic,
  getStockBasicByIndustry,
  formatListDate,
  type StockBasic
} from '@/api/stock'
import {
  Search,
  Refresh,
  TrendCharts,
  OfficeBuilding,
  MapLocation,
  Calendar,
  Filter,
  Grid
} from '@element-plus/icons-vue'

const loading = ref(false)
const stockList = ref<StockBasic[]>([])
const total = ref(0)
const searchQuery = ref('')
const selectedIndustry = ref('')
const currentPage = ref(1)
const pageSize = ref(20)

// 市场类型标签颜色
const marketTypeMap: Record<string, any> = {
  '主板': 'primary',
  '创业板': 'success',
  '科创板': 'warning',
  '北交所': 'danger',
}

// 统计卡片数据
const stats = computed(() => {
  const list = stockList.value
  const totalCount = total.value || list.length
  const mainBoard = list.filter(s => s.market === '主板').length
  const chiNext = list.filter(s => s.market === '创业板').length
  const starBoard = list.filter(s => s.market === '科创板').length
  return { totalCount, mainBoard, chiNext, starBoard }
})

// 行业列表（去重，用于下拉筛选）
const industryOptions = computed(() => {
  const set = new Set<string>()
  stockList.value.forEach(s => {
    if (s.industry) set.add(s.industry)
  })
  return Array.from(set).sort()
})

// 分页后的列表（纯前端分页）
const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return stockList.value.slice(start, start + pageSize.value)
})

// 加载全量数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getStockBasicList()
    stockList.value = res.list
    total.value = res.total
    selectedIndustry.value = ''
    searchQuery.value = ''
    currentPage.value = 1
  } finally {
    loading.value = false
  }
}

// 关键词搜索
const handleSearch = async () => {
  if (!searchQuery.value.trim()) {
    await fetchData()
    return
  }
  loading.value = true
  try {
    const res = await searchStockBasic(searchQuery.value.trim())
    stockList.value = res.list
    total.value = res.total
    selectedIndustry.value = ''
    currentPage.value = 1
  } finally {
    loading.value = false
  }
}

// 按行业筛选
const handleIndustryFilter = async (industry: string) => {
  if (!industry) {
    await fetchData()
    return
  }
  loading.value = true
  try {
    const res = await getStockBasicByIndustry(industry)
    stockList.value = res.list
    total.value = res.total
    searchQuery.value = ''
    currentPage.value = 1
  } finally {
    loading.value = false
  }
}

// 重置
const handleReset = async () => {
  searchQuery.value = ''
  selectedIndustry.value = ''
  await fetchData()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
}

onMounted(() => {
  fetchData()
})
</script>

<template>
  <div class="fintech-dashboard">
    <div class="page-header">
      <h1 class="page-title">股票基础信息</h1>
      <p class="page-subtitle">Market Overview & Stock Registry</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-indigo">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">股票总数</div>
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
            <div class="stat-label">主板</div>
            <div class="stat-value">{{ stats.mainBoard }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-emerald">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">创业板</div>
            <div class="stat-value">{{ stats.chiNext }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-orange">
            <el-icon><MapLocation /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">科创板</div>
            <div class="stat-value">{{ stats.starBoard }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 查询与操作区域 -->
    <div class="fintech-panel search-panel">
      <el-form :inline="true" class="search-form" @submit.prevent>
        <el-form-item label="检索">
          <el-input
            v-model="searchQuery"
            placeholder="输入代码 / 名称 / 拼音"
            clearable
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            class="fintech-input"
          />
        </el-form-item>
        <el-form-item label="行业">
          <el-select
            v-model="selectedIndustry"
            placeholder="选择行业板块"
            clearable
            class="fintech-select"
            @change="handleIndustryFilter"
            :suffix-icon="Filter"
          >
            <el-option
              v-for="item in industryOptions"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item class="form-actions">
          <el-button type="primary" :icon="Search" @click="handleSearch" class="fintech-btn">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset" class="fintech-btn-plain">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格区域 -->
    <div class="fintech-panel table-panel" v-loading="loading">
      <div class="panel-header">
        <h2 class="panel-title">市场列表</h2>
        <el-button plain size="small" @click="fetchData" :icon="Refresh" class="refresh-action-btn">
          刷新数据
        </el-button>
      </div>

      <el-table
        :data="paginatedList"
        style="width: 100%"
        class="fintech-table"
        :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600, borderBottom: '1px solid #e2e8f0' }"
        :row-style="{ transition: 'all 0.2s' }"
      >
        <el-table-column type="index" label="#" width="60" align="center">
          <template #default="{ $index }">
            <span class="index-num">{{ (currentPage - 1) * pageSize + $index + 1 }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="tsCode" label="TS代码" width="120" sortable>
          <template #default="{ row }">
            <span class="mono-text text-muted">{{ row.tsCode }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="symbol" label="股票代码" width="110" align="center" sortable>
          <template #default="{ row }">
            <span class="mono-text font-bold">{{ row.symbol }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="股票名称" width="140" sortable>
          <template #default="{ row }">
            <span class="stock-name">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="industry" label="所属行业" width="130" sortable>
          <template #default="{ row }">
            <span 
              class="clickable-text"
              @click="handleIndustryFilter(row.industry)"
            >
              {{ row.industry || '-' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="area" label="所在地域" width="110" align="center" sortable>
          <template #default="{ row }">
            <span class="text-secondary">{{ row.area || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="market" label="市场类型" width="110" align="center" sortable>
          <template #default="{ row }">
            <div :class="['market-badge', `badge-${marketTypeMap[row.market || ''] || 'info'}`]">
              {{ row.market || '-' }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="cnspell" label="拼音" width="100" align="center" sortable>
          <template #default="{ row }">
            <span class="text-tertiary">{{ row.cnspell || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="listDate" label="上市日期" width="130" align="center" sortable>
          <template #default="{ row }">
            <span class="mono-text text-secondary date-format">
              {{ formatListDate(row.listDate) }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="actName" label="实控人" min-width="140" sortable show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-secondary">{{ row.actName || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="actEntType" label="企业性质" width="130" align="center" sortable>
          <template #default="{ row }">
            <span class="text-secondary">{{ row.actEntType || '-' }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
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
.bg-orange { background: linear-gradient(135deg, #f97316, #ea580c); }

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
  width: 260px;
}
.fintech-select {
  width: 200px;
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
}
.refresh-action-btn {
  border-radius: 6px;
}

/* Table Overrides */
:deep(.el-table) {
  --el-table-border-color: #f1f5f9;
  --el-table-header-bg-color: #f8fafc;
  --el-table-row-hover-bg-color: #f8fafc;
}
:deep(.el-table td.el-table__cell) {
  padding: 12px 0;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.el-table th.el-table__cell) {
  padding: 12px 0;
}
:deep(.el-table__inner-wrapper::before) {
  display: none; /* Remove bottom border of table */
}

/* Typography & Cells */
.index-num {
  font-size: 13px;
  color: #94a3b8;
}
.mono-text {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 13px;
}
.font-bold {
  font-weight: 600;
  color: #0f172a;
}
.stock-name {
  font-weight: 600;
  color: #1e293b;
}
.text-muted { color: #64748b; }
.text-secondary { color: #475569; }
.text-tertiary { color: #94a3b8; }

.clickable-text {
  color: #3b82f6;
  cursor: pointer;
  font-weight: 500;
}
.clickable-text:hover {
  text-decoration: underline;
}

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

