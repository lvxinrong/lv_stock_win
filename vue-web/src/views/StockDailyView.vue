<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  getStockDailyByCode,
  getStockDailyByTradeDate,
  getStockDailyByRange,
  type StockDaily,
  type PageResult
} from '@/api/stockDaily'
import { formatCalDate, dateToStr } from '@/api/tradeCal'
import {
  Search,
  Refresh,
  TrendCharts,
  ArrowUp,
  ArrowDown,
  Minus,
  DataLine,
  Histogram,
  Coin,
  Calendar
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tsCode = ref('')
const tradeDate = ref('')
const dateRange = ref<[Date, Date] | null>(null)

const dailyList = ref<StockDaily[]>([])
const total = ref(0)
const pages = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 统计（基于当前页数据做概览）
const stats = computed(() => {
  const list = dailyList.value
  const totalCount = total.value
  const up = list.filter(d => (d.pctChg || 0) > 0).length
  const down = list.filter(d => (d.pctChg || 0) < 0).length
  const flat = list.length - up - down
  const avgPct = list.length > 0
    ? list.reduce((sum, d) => sum + (d.pctChg || 0), 0) / list.length
    : 0
  const totalVol = list.reduce((sum, d) => sum + (d.vol || 0), 0)
  const totalAmount = list.reduce((sum, d) => sum + (d.amount || 0), 0)
  return { totalCount, up, down, flat, avgPct, totalVol, totalAmount }
})

// 智能查询：根据输入条件自动选择接口，tsCode 非必填
const handleQuery = async () => {
  const hasTsCode = !!tsCode.value.trim()
  const hasTradeDate = !!tradeDate.value
  const hasRange = dateRange.value && dateRange.value.length === 2

  if (!hasTsCode && !hasTradeDate && !hasRange) {
    ElMessage.warning('请输入 TS 代码或选择日期/范围进行查询')
    return
  }

  loading.value = true
  try {
    let res: PageResult<StockDaily>

    if (hasTsCode && hasRange) {
      // tsCode + 范围 → range 接口
      const [s, e] = dateRange.value!
      res = await getStockDailyByRange(
        tsCode.value.trim(),
        dateToStr(s),
        dateToStr(e),
        currentPage.value,
        pageSize.value
      )
    } else if (hasTsCode && !hasRange) {
      // 只有 tsCode → 按股票查询全部历史
      res = await getStockDailyByCode(
        tsCode.value.trim(),
        currentPage.value,
        pageSize.value
      )
    } else if (hasTradeDate) {
      // 没有 tsCode，有日期 → 按日期查全市场
      const dateStr = tradeDate.value.replace(/-/g, '')
      res = await getStockDailyByTradeDate(
        dateStr,
        currentPage.value,
        pageSize.value
      )
    } else {
      // 有范围但没 tsCode，暂不支持，走 tradeDate 兜底
      ElMessage.warning('日期范围查询需同时输入 TS 代码')
      loading.value = false
      return
    }

    dailyList.value = res.list
    total.value = res.total
    pages.value = res.pages
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  tsCode.value = ''
  tradeDate.value = ''
  dateRange.value = null
  dailyList.value = []
  total.value = 0
  pages.value = 0
  currentPage.value = 1
  pageSize.value = 20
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

// 涨跌幅颜色
const getPctColor = (val?: number) => {
  if (val === undefined || val === null) return '#64748b'
  return val > 0 ? '#ef4444' : val < 0 ? '#22c55e' : '#64748b'
}

const getPctTagType = (val?: number): any => {
  if (val === undefined || val === null) return 'info'
  return val > 0 ? 'danger' : val < 0 ? 'success' : 'info'
}

// 格式化成交量 / 成交额
const formatVol = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 10000) return (val / 10000).toFixed(2) + '万手'
  return val.toFixed(0) + '手'
}

const formatAmount = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 100000000) return (val / 100000000).toFixed(2) + '亿'
  if (val >= 10000) return (val / 10000).toFixed(2) + '万'
  return val.toFixed(0)
}
</script>

<template>
  <div class="stock-daily-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon blue">
              <el-icon><Histogram /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.totalCount }}</div>
              <div class="stats-label">总记录数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon red">
              <el-icon><ArrowUp /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value" style="color: #ef4444">{{ stats.up }}</div>
              <div class="stats-label">上涨</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon green">
              <el-icon><ArrowDown /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value" style="color: #22c55e">{{ stats.down }}</div>
              <div class="stats-label">下跌</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon gray">
              <el-icon><Minus /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.flat }}</div>
              <div class="stats-label">平盘</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon purple">
              <el-icon><DataLine /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value" :style="{ color: getPctColor(stats.avgPct) }">
                {{ stats.avgPct > 0 ? '+' : '' }}{{ stats.avgPct.toFixed(2) }}%
              </div>
              <div class="stats-label">平均涨跌</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon orange">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ formatAmount(stats.totalAmount) }}</div>
              <div class="stats-label">总成交额(千元)</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 查询区域 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" class="search-form">
        <el-form-item label="TS代码">
          <el-input
            v-model="tsCode"
            placeholder="如 000001.SZ（可选）"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="交易日期">
          <el-date-picker
            v-model="tradeDate"
            type="date"
            placeholder="选择交易日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 180px"
            :disabled="!!dateRange"
          />
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 280px"
            :disabled="!!tradeDate"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 8px"
      >
        <template #title>
          <span style="font-size: 13px">支持多种查询组合：只输 TS 代码查个股历史；只选日期查全市场；两者结合查个股某日/某范围。</span>
        </template>
      </el-alert>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never" v-loading="loading">
      <template #header>
        <div class="table-header">
          <span class="table-title">
            <el-icon><TrendCharts /></el-icon>
            每日行情数据
          </span>
          <span v-if="pages > 0" class="page-info">共 {{ pages }} 页</span>
        </div>
      </template>

      <el-table
        :data="dailyList"
        stripe
        highlight-current-row
        style="width: 100%"
        :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: 600 }"
      >
        <el-table-column type="index" label="序号" width="70" align="center" :index="(i: number) => i + 1 + (currentPage - 1) * pageSize" />

        <el-table-column prop="tsCode" label="TS代码" width="130" sortable>
          <template #default="{ row }">
            <el-tag size="small" effect="plain" type="info">{{ row.tsCode }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="name" label="股票名称" width="120" sortable>
          <template #default="{ row }">
            <span class="stock-name">{{ row.stockName || '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="tradeDate" label="交易日期" width="130" align="center" sortable>
          <template #default="{ row }">
            <span class="mono-font">{{ formatCalDate(row.tradeDate) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="open" label="开盘价" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.open?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="high" label="最高价" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font" style="color: #ef4444">{{ row.high?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="low" label="最低价" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font" style="color: #22c55e">{{ row.low?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="close" label="收盘价" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font" :style="{ color: getPctColor(row.pctChg), fontWeight: 600 }">
              {{ row.close?.toFixed(2) ?? '-' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="preClose" label="昨收价" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.preClose?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="change" label="涨跌额" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font" :style="{ color: getPctColor(row.change) }">
              {{ row.change !== undefined ? (row.change > 0 ? '+' : '') + row.change.toFixed(2) : '-' }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="pctChg" label="涨跌幅" width="120" align="center" sortable>
          <template #default="{ row }">
            <el-tag size="small" :type="getPctTagType(row.pctChg)" effect="dark">
              {{ row.pctChg !== undefined ? (row.pctChg > 0 ? '+' : '') + row.pctChg.toFixed(2) + '%' : '-' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="vol" label="成交量" width="130" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatVol(row.vol) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="amount" label="成交额(千元)" width="150" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatAmount(row.amount) }}</span>
          </template>
        </el-table-column>
      </el-table>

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
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.stock-daily-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-row {
  margin-bottom: 8px;
}

.stats-card :deep(.el-card__body) {
  padding: 20px;
}

.stats-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stats-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #fff;
}

.stats-icon.blue {
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
}
.stats-icon.red {
  background: linear-gradient(135deg, #ef4444, #f87171);
}
.stats-icon.green {
  background: linear-gradient(135deg, #22c55e, #4ade80);
}
.stats-icon.gray {
  background: linear-gradient(135deg, #64748b, #94a3b8);
}
.stats-icon.purple {
  background: linear-gradient(135deg, #8b5cf6, #a78bfa);
}
.stats-icon.orange {
  background: linear-gradient(135deg, #f97316, #fb923c);
}

.stats-info {
  flex: 1;
}

.stats-value {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.stats-label {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

.search-card {
  border-radius: 8px;
}

.search-form {
  margin-bottom: -18px;
}

.table-card {
  border-radius: 8px;
  flex: 1;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-info {
  font-size: 13px;
  color: #94a3b8;
}

.num-font {
  font-family: 'Roboto Mono', 'SF Mono', Monaco, monospace;
  font-variant-numeric: tabular-nums;
}

.mono-font {
  font-family: 'Roboto Mono', 'SF Mono', Monaco, monospace;
  font-variant-numeric: tabular-nums;
}

.stock-name {
  font-weight: 600;
  color: #1e293b;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
