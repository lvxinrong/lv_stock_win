<script setup lang="ts">
import { ref, computed, watch, onMounted, shallowRef, nextTick } from 'vue'
import {
  getLimitListByTradeDate,
  getLimitListByCode,
  getLimitListByType,
  type LimitListRecord,
  type PageResult
} from '@/api/limitList'
import { formatCalDate } from '@/api/tradeCal'
import {
  Search,
  Refresh,
  Top,
  Bottom,
  DataLine,
  Unlock,
  Coin,
  CollectionTag,
  TrendCharts
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const loading = ref(false)
const tradeDate = ref('')
const tsCode = ref('')
const limitType = ref('')

const dataList = ref<LimitListRecord[]>([])
const total = ref(0)
const pages = ref(0)
const currentPage = ref(1)
const pageSize = ref(50)

// 图表实例
const barChartRef = ref<HTMLElement | null>(null)
const lineChartRef = ref<HTMLElement | null>(null)
let barChart: echarts.ECharts | null = null
let lineChart: echarts.ECharts | null = null

// 初始化默认查询当天（为了演示，采用一个固定的当月最新日期或由用户手动选择）
// 这里默认使用当天的字符串
const initDate = () => {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  tradeDate.value = `${y}-${m}-${d}`
}

// 统计
const stats = computed(() => {
  const list = dataList.value
  const totalCount = total.value
  const upCount = list.filter(d => d.limitType === '涨停池').length
  const downCount = list.filter(d => d.limitType === '跌停池').length
  const openCount = list.filter(d => (d.openNum || 0) > 0).length
  const avgLimitAmount = list.length > 0
    ? list.reduce((sum, d) => sum + (d.limitAmount || 0), 0) / list.length
    : 0
  return { totalCount, upCount, downCount, openCount, avgLimitAmount }
})

// 图表渲染
const renderCharts = () => {
  if (!barChartRef.value || !lineChartRef.value) return

  if (!barChart) barChart = echarts.init(barChartRef.value)
  if (!lineChart) lineChart = echarts.init(lineChartRef.value)

  // 1. 柱状图：展示当前数据中的市场分布（如主板、创业板、科创板的涨跌停数量）
  const marketMap: Record<string, { up: number, down: number }> = {}
  dataList.value.forEach(item => {
    const m = item.marketType || '其他'
    if (!marketMap[m]) marketMap[m] = { up: 0, down: 0 }
    if (item.limitType === '涨停池') marketMap[m].up++
    else if (item.limitType === '跌停池') marketMap[m].down++
  })

  const markets = Object.keys(marketMap)
  const upData = markets.map(m => marketMap[m]!.up)
  const downData = markets.map(m => marketMap[m]!.down)

  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['涨停', '跌停'], bottom: 0, icon: 'circle' },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: { type: 'category', data: markets, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b' } },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
    series: [
      { name: '涨停', type: 'bar', stack: 'total', itemStyle: { color: '#ef4444', borderRadius: [0, 0, 0, 0] }, barWidth: '40%', data: upData },
      { name: '跌停', type: 'bar', stack: 'total', itemStyle: { color: '#22c55e', borderRadius: [4, 4, 0, 0] }, barWidth: '40%', data: downData }
    ]
  })

  // 2. 折线图：如果有 TS 代码，则展示个股历史连板/价格趋势；如果是单日，则展示封单金额分布
  const hasTsCode = !!tsCode.value.trim()
  if (hasTsCode) {
    // 个股历史价格趋势
    const dates = dataList.value.map(d => formatCalDate(d.tradeDate)).reverse()
    const prices = dataList.value.map(d => d.price).reverse()
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '10%', top: '10%', containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: dates, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b' } },
      yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }, axisLabel: { color: '#64748b' }, scale: true },
      series: [
        {
          name: '涨跌停价', type: 'line', data: prices,
          smooth: true,
          itemStyle: { color: '#3b82f6' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(59,130,246,0.3)' }, { offset: 1, color: 'rgba(59,130,246,0.05)' }]) }
        }
      ]
    })
  } else {
    // 单日全市场：按股票展示封单金额前 20 名的折线（示意）
    const sorted = [...dataList.value].sort((a, b) => (b.limitAmount || 0) - (a.limitAmount || 0)).slice(0, 20)
    const names = sorted.map(d => d.name || d.tsCode)
    const amounts = sorted.map(d => ((d.limitAmount || 0) / 100000000).toFixed(2)) // 转亿元
    lineChart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b} <br/>封单金额: {c} 亿元' },
      grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: names, axisLabel: { rotate: 45, color: '#64748b', fontSize: 10 }, axisLine: { lineStyle: { color: '#cbd5e1' } } },
      yAxis: { type: 'value', name: '封单(亿)', nameTextStyle: { color: '#94a3b8', fontSize: 10 }, splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [
        {
          name: '封单金额', type: 'line', data: amounts,
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          itemStyle: { color: '#8b5cf6' },
          lineStyle: { width: 3, shadowColor: 'rgba(139,92,246,0.3)', shadowBlur: 10, shadowOffsetY: 5 }
        }
      ]
    })
  }
}

// 查询
const handleQuery = async () => {
  const hasTradeDate = !!tradeDate.value
  const hasTsCode = !!tsCode.value.trim()
  const hasType = !!limitType.value

  if (!hasTradeDate && !hasTsCode) {
    ElMessage.warning('请输入交易日期或 TS 代码')
    return
  }

  loading.value = true
  try {
    let res: PageResult<LimitListRecord>

    if (hasTsCode) {
      // 优先按股票查询历史涨跌停
      res = await getLimitListByCode(tsCode.value.trim(), currentPage.value, pageSize.value)
    } else if (hasTradeDate && hasType) {
      // 按日期+类型筛选
      const dateStr = tradeDate.value.replace(/-/g, '')
      res = await getLimitListByType(dateStr, limitType.value, currentPage.value, pageSize.value)
    } else if (hasTradeDate) {
      // 按日期查全部
      const dateStr = tradeDate.value.replace(/-/g, '')
      res = await getLimitListByTradeDate(dateStr, currentPage.value, pageSize.value)
    } else {
      return
    }

    dataList.value = res.list
    total.value = res.total
    pages.value = res.pages

    nextTick(() => {
      renderCharts()
    })
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  initDate()
  tsCode.value = ''
  limitType.value = ''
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

// 涨跌停颜色
const getLimitTagType = (type?: string): any => {
  if (type === '涨停池') return 'danger'
  if (type === '跌停池') return 'success'
  return 'info'
}

const getPctColor = (val?: number) => {
  if (val === undefined || val === null) return '#64748b'
  return val > 0 ? '#ef4444' : val < 0 ? '#22c55e' : '#64748b'
}

// 格式化金额
const formatAmount = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 100000000) return (val / 100000000).toFixed(2) + '亿'
  if (val >= 10000) return (val / 10000).toFixed(2) + '万'
  return val.toFixed(0)
}

// 格式化封单量
const formatOrder = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 10000) return (val / 10000).toFixed(2) + '万'
  return val.toFixed(0)
}

onMounted(() => {
  initDate()
  handleQuery()

  // 监听窗口大小变化调整图表
  window.addEventListener('resize', () => {
    barChart?.resize()
    lineChart?.resize()
  })
})
</script>

<template>
  <div class="fintech-dashboard">
    <!-- Header -->
    <div class="page-header">
      <h1 class="page-title">涨跌停分析</h1>
      <p class="page-subtitle">Market Limit Up/Down Analytics</p>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-blue">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">总记录数</div>
            <div class="stat-value">{{ stats.totalCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-red">
            <el-icon><Top /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">涨停数</div>
            <div class="stat-value text-red">{{ stats.upCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-green">
            <el-icon><Bottom /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">跌停数</div>
            <div class="stat-value text-green">{{ stats.downCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-orange">
            <el-icon><Unlock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">炸板数</div>
            <div class="stat-value">{{ stats.openCount }}</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <div class="fintech-stat-card">
          <div class="stat-icon-wrapper bg-purple">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">平均封单金额</div>
            <div class="stat-value">{{ formatAmount(stats.avgLimitAmount) }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表与查询区域 -->
    <el-row :gutter="20" class="charts-row">
      <!-- 图表区 -->
      <el-col :span="16">
        <div class="fintech-panel charts-panel">
          <div class="chart-box">
            <div class="chart-header">市场分布 (柱状图)</div>
            <div class="chart-content" ref="barChartRef"></div>
          </div>
          <div class="chart-divider"></div>
          <div class="chart-box">
            <div class="chart-header">{{ tsCode ? '个股历史趋势' : '封单金额 TOP20 (折线图)' }}</div>
            <div class="chart-content" ref="lineChartRef"></div>
          </div>
        </div>
      </el-col>

      <!-- 查询控制台 -->
      <el-col :span="8">
        <div class="fintech-panel search-panel">
          <div class="panel-header" style="padding: 0 0 16px 0; border-bottom: 1px solid #e2e8f0; margin-bottom: 16px;">
            <h2 class="panel-title" style="font-size: 16px;">数据检索面板</h2>
          </div>
          <el-form class="search-form" label-position="top" @submit.prevent>
            <el-form-item label="交易日期 (默认当前日期)">
              <el-date-picker
                v-model="tradeDate"
                type="date"
                placeholder="选择交易日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                class="fintech-input w-full"
                :disabled="!!tsCode"
                @change="handleQuery"
              />
            </el-form-item>
            <el-form-item label="TS代码 (优先)">
              <el-input
                v-model="tsCode"
                placeholder="如 000001.SZ（可选）"
                clearable
                class="fintech-input w-full"
                @keyup.enter="handleQuery"
                :disabled="!!tradeDate && !!limitType"
              />
            </el-form-item>
            <el-form-item label="类型">
              <el-select
                v-model="limitType"
                placeholder="全部"
                clearable
                class="fintech-input w-full"
                :disabled="!!tsCode"
                @change="handleQuery"
              >
                <el-option label="涨停池" value="涨停池" />
                <el-option label="跌停池" value="跌停池" />
              </el-select>
            </el-form-item>
            <el-form-item class="form-actions mt-4">
              <el-button type="primary" :icon="Search" @click="handleQuery" class="fintech-btn w-full mb-2">执行查询</el-button>
              <el-button :icon="Refresh" @click="handleReset" class="fintech-btn-plain w-full" style="margin-left: 0;">重置条件</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <div class="fintech-panel table-panel" v-loading="loading">
      <div class="panel-header">
        <h2 class="panel-title">
          <el-icon class="mr-2"><CollectionTag /></el-icon>
          涨跌停记录明细
        </h2>
        <span v-if="pages > 0" class="page-info">共 {{ pages }} 页</span>
      </div>

      <el-table
        :data="dataList"
        style="width: 100%"
        class="fintech-table"
        :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600, borderBottom: '1px solid #e2e8f0' }"
        :row-style="{ transition: 'all 0.2s' }"
      >
        <el-table-column type="index" label="#" width="60" align="center" :index="(i: number) => i + 1 + (currentPage - 1) * pageSize" />

        <el-table-column label="股票 / 代码" min-width="150" sortable prop="tsCode">
          <template #default="{ row }">
            <div class="asset-cell">
              <span class="font-bold stock-name text-base">{{ row.name || '-' }}</span>
              <span class="mono-text text-muted mt-1">{{ row.tsCode }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="tradeDate" label="交易日期" min-width="120" sortable>
          <template #default="{ row }">
            <span class="mono-text text-secondary">{{ formatCalDate(row.tradeDate) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="limitType" label="类型/状态" min-width="120" sortable>
          <template #default="{ row }">
            <div class="asset-cell">
              <span :class="['market-badge', row.limitType === '涨停池' ? 'badge-danger' : row.limitType === '跌停池' ? 'badge-success' : 'badge-info']">
                {{ row.limitType || '-' }}
              </span>
              <span class="text-xs text-muted mt-1">{{ row.status || '-' }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="价格 / 涨跌幅" min-width="140" align="right" sortable prop="pctChg">
          <template #default="{ row }">
            <div class="asset-cell" style="align-items: flex-end;">
              <span class="mono-text font-bold" :style="{ color: getPctColor(row.pctChg) }">
                {{ row.price?.toFixed(2) ?? '-' }}
              </span>
              <span class="mono-text text-xs mt-1" :style="{ color: getPctColor(row.pctChg) }">
                {{ row.pctChg !== undefined ? (row.pctChg > 0 ? '+' : '') + row.pctChg.toFixed(2) + '%' : '-' }}
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="marketType" label="市场" min-width="90" align="center" sortable>
          <template #default="{ row }">
            <el-tag size="small" type="info" effect="plain" style="border: none; background: #f1f5f9; color: #64748b;">
              {{ row.marketType || '-' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="tag" label="概念标签" min-width="140" sortable show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-secondary text-sm">{{ row.tag || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="luDesc" label="涨停原因" min-width="180" sortable show-overflow-tooltip>
          <template #default="{ row }">
            <span class="text-secondary text-sm">{{ row.luDesc || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="封单金额 / 封单量" min-width="160" align="right" sortable prop="limitAmount">
          <template #default="{ row }">
            <div class="asset-cell" style="align-items: flex-end;">
              <span class="mono-text font-bold text-slate-800">{{ formatAmount(row.limitAmount) }}</span>
              <span class="mono-text text-tertiary text-xs mt-1">{{ formatOrder(row.limitOrder) }} 股</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="换手 / 成交额" min-width="140" align="right" sortable prop="turnoverRate">
          <template #default="{ row }">
            <div class="asset-cell" style="align-items: flex-end;">
              <span class="mono-text font-bold text-slate-700">{{ row.turnoverRate?.toFixed(2) ?? '-' }}%</span>
              <span class="mono-text text-tertiary text-xs mt-1">{{ formatAmount(row.turnover) }}</span>
            </div>
          </template>
        </el-table-column>
      </el-table>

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
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: white;
}
.bg-blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.bg-red { background: linear-gradient(135deg, #ef4444, #dc2626); }
.bg-green { background: linear-gradient(135deg, #10b981, #059669); }
.bg-orange { background: linear-gradient(135deg, #f97316, #ea580c); }
.bg-purple { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

.stat-info {
  flex: 1;
}
.stat-label {
  font-size: 12px;
  font-weight: 500;
  color: #64748b;
  margin-bottom: 4px;
}
.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
  line-height: 1;
}
.text-red { color: #ef4444 !important; }
.text-green { color: #10b981 !important; }

/* Panels */
.fintech-panel {
  background: #ffffff;
  border-radius: 12px;
  padding: 20px 24px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px -1px rgba(0, 0, 0, 0.05);
  border: 1px solid #e2e8f0;
  height: 100%;
  box-sizing: border-box;
}

/* Charts Panel */
.charts-row {
  margin-bottom: 4px;
}
.charts-panel {
  display: flex;
  padding: 16px 0;
}
.chart-box {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0 20px;
}
.chart-header {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin-bottom: 12px;
}
.chart-content {
  flex: 1;
  min-height: 240px;
}
.chart-divider {
  width: 1px;
  background-color: #f1f5f9;
  margin: 0 10px;
}

/* Search Panel */
.search-panel {
  display: flex;
  flex-direction: column;
}
.search-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #475569;
  padding-bottom: 4px;
  font-size: 13px;
}
.w-full { width: 100% !important; }
.mt-4 { margin-top: 16px; }
.mb-2 { margin-bottom: 8px; }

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
.page-info {
  font-size: 13px;
  color: #64748b;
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
.asset-cell {
  display: flex;
  flex-direction: column;
  justify-content: center;
  line-height: 1.4;
}
.mt-1 { margin-top: 4px; }
.text-base { font-size: 14px; }
.text-sm { font-size: 13px; }
.text-xs { font-size: 11px; }
.text-slate-800 { color: #1e293b; }
.text-slate-700 { color: #334155; }

.mono-text {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-variant-numeric: tabular-nums;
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
.badge-danger { background: #fef2f2; color: #dc2626; }
.badge-success { background: #ecfdf5; color: #059669; }
.badge-info { background: #f8fafc; color: #475569; }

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
