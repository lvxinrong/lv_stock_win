<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import {
  getTradeCalByMonth,
  getTradeCalByRange,
  getTradeCalOpenDays,
  dateToStr,
  monthToStr,
  formatCalDate,
  type TradeCalRecord
} from '@/api/tradeCal'
import {
  Calendar,
  OfficeBuilding,
  Sunrise,
  MoonNight,
  Refresh,
  DataLine,
  Filter
} from '@element-plus/icons-vue'

const loading = ref(false)
const exchange = ref('SSE')
const calendarDate = ref(new Date())
const monthData = ref<TradeCalRecord[]>([])
const viewMode = ref<'calendar' | 'list'>('calendar')

// 日期范围筛选（列表视图用）
const dateRange = ref<[Date, Date] | null>(null)
const listData = ref<TradeCalRecord[]>([])
const listTotal = ref(0)
const listPage = ref(1)
const listPageSize = ref(20)

// 当前月份字符串
const currentMonthStr = computed(() => monthToStr(calendarDate.value))

// 以日期为 key 的数据映射（用于日历单元格渲染）
const dateMap = computed(() => {
  const map = new Map<string, TradeCalRecord>()
  monthData.value.forEach(item => {
    map.set(item.calDate, item)
  })
  return map
})

// 统计
const stats = computed(() => {
  const list = monthData.value
  const total = list.length
  const openDays = list.filter(d => d.isOpen === 1).length
  const closeDays = total - openDays
  const ratio = total > 0 ? Math.round((openDays / total) * 100) : 0
  return { total, openDays, closeDays, ratio }
})

// 加载某月数据
const loadMonthData = async () => {
  loading.value = true
  try {
    const res = await getTradeCalByMonth(exchange.value, currentMonthStr.value)
    monthData.value = res.list
  } finally {
    loading.value = false
  }
}

// 加载范围数据（列表视图）
const loadRangeData = async () => {
  if (!dateRange.value || dateRange.value.length < 2) {
    // 默认加载当月
    const start = new Date(calendarDate.value.getFullYear(), calendarDate.value.getMonth(), 1)
    const end = new Date(calendarDate.value.getFullYear(), calendarDate.value.getMonth() + 1, 0)
    dateRange.value = [start, end]
  }
  loading.value = true
  try {
    const [s, e] = dateRange.value
    const res = await getTradeCalByRange(exchange.value, dateToStr(s), dateToStr(e))
    listData.value = res.list
    listTotal.value = res.total
    listPage.value = 1
  } finally {
    loading.value = false
  }
}

// 日历翻页或交易所变化时重新加载
watch([() => exchange.value, () => currentMonthStr.value], () => {
  if (viewMode.value === 'calendar') {
    loadMonthData()
  } else {
    loadRangeData()
  }
})

// 监听视图切换
watch(viewMode, (val) => {
  if (val === 'calendar') {
    loadMonthData()
  } else {
    loadRangeData()
  }
})

// 监听日历内部翻页（v-model 变化）
watch(calendarDate, (newVal, oldVal) => {
  if (!newVal || !oldVal) return
  const newMonth = monthToStr(newVal)
  const oldMonth = monthToStr(oldVal)
  if (newMonth !== oldMonth) {
    // 月份变了，自动加载
  }
})

// 列表分页
const paginatedList = computed(() => {
  const start = (listPage.value - 1) * listPageSize.value
  return listData.value.slice(start, start + listPageSize.value)
})

const handleListSizeChange = (val: number) => {
  listPageSize.value = val
  listPage.value = 1
}

const handleListPageChange = (val: number) => {
  listPage.value = val
}

// 日历单元格样式
const getDayClass = (dayStr: string): string => {
  const record = dateMap.value.get(dayStr.replace(/-/g, ''))
  if (!record) return ''
  return record.isOpen === 1 ? 'trade-day' : 'rest-day'
}

const getDayRecord = (dayStr: string): TradeCalRecord | undefined => {
  return dateMap.value.get(dayStr.replace(/-/g, ''))
}

onMounted(() => {
  loadMonthData()
})
</script>

<template>
  <div class="fintech-dashboard">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">交易日历</h1>
      <p class="page-subtitle">Trading Schedule & Market Calendar</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-indigo">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">当月天数</div>
            <div class="stat-value">{{ stats.total }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-emerald">
            <el-icon><Sunrise /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">交易日</div>
            <div class="stat-value text-emerald">{{ stats.openDays }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-slate">
            <el-icon><MoonNight /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">休市日</div>
            <div class="stat-value text-muted">{{ stats.closeDays }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-blue">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">交易占比</div>
            <div class="stat-value">{{ stats.ratio }}%</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <div class="fintech-panel filter-panel">
      <div class="filter-row">
        <div class="filter-left">
          <el-radio-group v-model="exchange" class="fintech-radio-group">
            <el-radio-button label="SSE">
              <el-icon><OfficeBuilding /></el-icon> 上交所
            </el-radio-button>
            <el-radio-button label="SZSE">
              <el-icon><OfficeBuilding /></el-icon> 深交所
            </el-radio-button>
          </el-radio-group>

          <el-date-picker
            v-if="viewMode === 'calendar'"
            v-model="calendarDate"
            type="month"
            placeholder="选择月份"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            class="fintech-datepicker ml-4"
            @change="loadMonthData"
          />
          
          <el-date-picker
            v-else
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            class="fintech-daterange ml-4"
            @change="loadRangeData"
          />
        </div>

        <div class="filter-right">
          <el-radio-group v-model="viewMode" class="fintech-radio-group mr-3">
            <el-radio-button label="calendar">日历视图</el-radio-button>
            <el-radio-button label="list">列表视图</el-radio-button>
          </el-radio-group>
          <el-button :icon="Refresh" plain @click="viewMode === 'calendar' ? loadMonthData() : loadRangeData()" class="fintech-btn-plain">
            刷新
          </el-button>
        </div>
      </div>
    </div>

    <!-- 日历视图 -->
    <template v-if="viewMode === 'calendar'">
      <div class="fintech-panel calendar-panel" v-loading="loading">
        <el-calendar v-model="calendarDate" class="custom-calendar">
          <template #date-cell="{ data }">
            <div class="calendar-cell" :class="getDayClass(data.day)">
              <div class="day-header">
                <span class="day-number">{{ data.day.split('-')[2] }}</span>
                <div v-if="getDayRecord(data.day)" class="day-status">
                  <span :class="['market-badge', getDayRecord(data.day)!.isOpen === 1 ? 'badge-success' : 'badge-info']">
                    {{ getDayRecord(data.day)!.isOpen === 1 ? '交易日' : '休市' }}
                  </span>
                </div>
              </div>
              <div class="day-footer" v-if="getDayRecord(data.day)?.pretradeDate && getDayRecord(data.day)!.isOpen === 1">
                <span class="pre-date">上一交易日: {{ formatCalDate(getDayRecord(data.day)!.pretradeDate) }}</span>
              </div>
            </div>
          </template>
        </el-calendar>
      </div>

    </template>

    <!-- 列表视图 -->
    <template v-else>
      <div class="fintech-panel table-panel" v-loading="loading">
        <div class="panel-header">
          <h2 class="panel-title">交易日历列表</h2>
        </div>
        <el-table
          :data="paginatedList"
          style="width: 100%"
          class="fintech-table"
          :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600, borderBottom: '1px solid #e2e8f0' }"
          :row-style="{ transition: 'all 0.2s' }"
        >
          <el-table-column type="index" label="#" width="60" align="center" :index="(i: number) => i + 1 + (listPage - 1) * listPageSize" />
          <el-table-column prop="calDate" label="日期" width="130" align="center" sortable>
            <template #default="{ row }">
              <span class="mono-text font-bold">{{ formatCalDate(row.calDate) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isOpen" label="状态" width="110" align="center" sortable>
            <template #default="{ row }">
              <span :class="['market-badge', row.isOpen === 1 ? 'badge-success' : 'badge-info']">
                {{ row.isOpen === 1 ? '交易日' : '休市日' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="pretradeDate" label="上一交易日" width="140" align="center" sortable>
            <template #default="{ row }">
              <span class="mono-text text-secondary">{{ formatCalDate(row.pretradeDate) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="exchange" label="交易所" width="110" align="center">
            <template #default="{ row }">
              <span class="market-badge badge-primary">{{ row.exchange }}</span>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="listPage"
            v-model:page-size="listPageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="listTotal"
            layout="total, sizes, prev, pager, next, jumper"
            background
            @size-change="handleListSizeChange"
            @current-change="handleListPageChange"
            class="fintech-pagination"
          />
        </div>
      </div>
    </template>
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
.bg-slate { background: linear-gradient(135deg, #64748b, #475569); }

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
.text-emerald { color: #059669 !important; }
.text-muted { color: #475569 !important; }

/* Panels */
.fintech-panel {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
}

/* Filter Bar */
.filter-panel {
  padding: 16px 24px;
}
.filter-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
}
.filter-left, .filter-right {
  display: flex;
  align-items: center;
}
.ml-4 { margin-left: 16px; }
.mr-3 { margin-right: 12px; }

/* Radio Groups Overrides */
:deep(.fintech-radio-group .el-radio-button__inner) {
  background: #f8fafc;
  border-color: #e2e8f0;
  color: #64748b;
  font-weight: 500;
  box-shadow: none !important;
}
:deep(.fintech-radio-group .el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #3b82f6;
  border-color: #3b82f6;
  color: #ffffff;
}

/* DatePickers Overrides */
:deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
  border-radius: 6px;
  transition: all 0.2s;
  background-color: #f8fafc;
}
:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #94a3b8 inset !important;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6 inset, 0 0 0 3px rgba(59, 130, 246, 0.15) !important;
  background-color: #ffffff;
}

/* Buttons */
.fintech-btn-plain {
  border-radius: 6px;
  font-weight: 500;
}

/* Calendar Card */
.calendar-panel {
  padding: 0;
  overflow: hidden;
}
:deep(.custom-calendar) {
  --el-calendar-border: none;
  --el-calendar-header-border-bottom: 1px solid #e2e8f0;
  border-radius: 12px;
  background: transparent;
}
:deep(.custom-calendar .el-calendar__header) {
  padding: 16px 24px;
}
:deep(.custom-calendar .el-calendar__body) {
  padding: 16px 24px 24px;
}
:deep(.custom-calendar .el-calendar-day) {
  height: 100px;
  padding: 6px;
}
:deep(.custom-calendar .el-calendar-table td.is-selected) {
  background-color: transparent;
}
:deep(.custom-calendar .el-calendar-table td.is-today) {
  color: #3b82f6;
}

/* Calendar Cells */
.calendar-cell {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.2s ease;
  background: #f8fafc;
  border: 1px solid transparent;
}
.calendar-cell.trade-day {
  background: #ecfdf5;
  border-color: #d1fae5;
}
.calendar-cell.trade-day:hover {
  background: #d1fae5;
}
.calendar-cell.rest-day {
  background: #f1f5f9;
}
.calendar-cell.rest-day:hover {
  background: #e2e8f0;
}
.day-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}
.day-number {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
}
.day-footer {
  text-align: right;
}
.pre-date {
  font-size: 11px;
  color: #64748b;
  font-family: 'SFMono-Regular', monospace;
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
  display: none;
}

/* Typography & Cells */
.mono-text {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 13px;
}
.font-bold {
  font-weight: 600;
  color: #0f172a;
}
.text-secondary { color: #475569; }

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
.badge-info    { background: #f1f5f9; color: #475569; }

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
