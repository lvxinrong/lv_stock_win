<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  getStockDailyBasicByCode,
  getStockDailyBasicByTradeDate,
  getStockDailyBasicByRange,
  type StockDailyBasic,
  type PageResult
} from '@/api/stockDailyBasic'
import { formatCalDate, dateToStr } from '@/api/tradeCal'
import {
  Search,
  Refresh,
  TrendCharts,
  DataLine,
  PieChart,
  Money,
  ScaleToOriginal,
  Calendar
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tsCode = ref('')
const tradeDate = ref('')
const dateRange = ref<[Date, Date] | null>(null)

const dataList = ref<StockDailyBasic[]>([])
const total = ref(0)
const pages = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 统计（基于当前页数据）
const stats = computed(() => {
  const list = dataList.value
  const totalCount = total.value
  const avgPe = list.length > 0
    ? list.reduce((sum, d) => sum + (d.pe || 0), 0) / list.length
    : 0
  const avgPb = list.length > 0
    ? list.reduce((sum, d) => sum + (d.pb || 0), 0) / list.length
    : 0
  const avgTurnover = list.length > 0
    ? list.reduce((sum, d) => sum + (d.turnoverRate || 0), 0) / list.length
    : 0
  const totalMv = list.reduce((sum, d) => sum + (d.totalMv || 0), 0)
  return { totalCount, avgPe, avgPb, avgTurnover, totalMv }
})

// 查询
const handleQuery = async () => {
  const hasTsCode = !!tsCode.value.trim()
  const hasTradeDate = !!tradeDate.value
  const hasRange = dateRange.value && dateRange.value.length === 2

  if (!hasTsCode && !hasTradeDate && !hasRange) {
    ElMessage.warning('请输入 TS 代码或选择日期进行查询')
    return
  }

  loading.value = true
  try {
    let res: PageResult<StockDailyBasic> | { list: StockDailyBasic[]; total: number }

    if (hasTsCode && hasRange) {
      const [s, e] = dateRange.value!
      res = await getStockDailyBasicByRange(tsCode.value.trim(), dateToStr(s), dateToStr(e))
    } else if (hasTsCode && !hasRange) {
      res = await getStockDailyBasicByCode(tsCode.value.trim())
    } else if (hasTradeDate) {
      const dateStr = tradeDate.value.replace(/-/g, '')
      res = await getStockDailyBasicByTradeDate(dateStr, currentPage.value, pageSize.value)
    } else {
      ElMessage.warning('日期范围查询需同时输入 TS 代码')
      loading.value = false
      return
    }

    dataList.value = res.list
    total.value = res.total
    pages.value = (res as any).pages ?? 0
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  tsCode.value = ''
  tradeDate.value = ''
  dateRange.value = null
  dataList.value = []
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

// 格式化市值
const formatMv = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 10000) return (val / 10000).toFixed(2) + '亿'
  return val.toFixed(2) + '万'
}

// 格式化股本
const formatShare = (val?: number) => {
  if (val === undefined || val === null) return '-'
  if (val >= 10000) return (val / 10000).toFixed(2) + '亿股'
  return val.toFixed(2) + '万股'
}
</script>

<template>
  <div class="stock-daily-basic-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="12" :md="4" :lg="4">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon blue">
              <el-icon><DataLine /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.totalCount }}</div>
              <div class="stats-label">总记录数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon purple">
              <el-icon><PieChart /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.avgPe.toFixed(2) }}</div>
              <div class="stats-label">平均市盈率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon orange">
              <el-icon><ScaleToOriginal /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.avgPb.toFixed(2) }}</div>
              <div class="stats-label">平均市净率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon success">
              <el-icon><TrendCharts /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ stats.avgTurnover.toFixed(2) }}%</div>
              <div class="stats-label">平均换手率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="5" :lg="5">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon warning">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ formatMv(stats.totalMv) }}</div>
              <div class="stats-label">总市值合计</div>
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
      <el-alert type="info" :closable="false" show-icon style="margin-top: 8px">
        <template #title>
          <span style="font-size: 13px">支持多种查询组合：只输 TS 代码查个股历史指标；只选日期查全市场估值；两者结合查个股某日/某范围。</span>
        </template>
      </el-alert>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="never" v-loading="loading">
      <template #header>
        <div class="table-header">
          <span class="table-title">
            <el-icon><PieChart /></el-icon>
            每日指标数据
          </span>
          <span v-if="pages > 0" class="page-info">共 {{ pages }} 页</span>
        </div>
      </template>

      <el-table
        :data="dataList"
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

        <el-table-column prop="close" label="收盘价" width="100" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.close?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="turnoverRate" label="换手率(%)" width="120" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.turnoverRate?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="volumeRatio" label="量比" width="100" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.volumeRatio?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="pe" label="市盈率" width="100" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.pe?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="peTtm" label="PE(TTM)" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.peTtm?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="pb" label="市净率" width="100" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.pb?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="ps" label="市销率" width="100" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.ps?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="dvRatio" label="股息率(%)" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ row.dvRatio?.toFixed(2) ?? '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="totalShare" label="总股本" width="130" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatShare(row.totalShare) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="floatShare" label="流通股本" width="130" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatShare(row.floatShare) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="totalMv" label="总市值" width="130" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatMv(row.totalMv) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="circMv" label="流通市值" width="130" align="right" sortable>
          <template #default="{ row }">
            <span class="num-font">{{ formatMv(row.circMv) }}</span>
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
.stock-daily-basic-page {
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
.stats-icon.purple {
  background: linear-gradient(135deg, #8b5cf6, #a78bfa);
}
.stats-icon.orange {
  background: linear-gradient(135deg, #f97316, #fb923c);
}
.stats-icon.success {
  background: linear-gradient(135deg, #16a34a, #22c55e);
}
.stats-icon.warning {
  background: linear-gradient(135deg, #d97706, #f59e0b);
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
