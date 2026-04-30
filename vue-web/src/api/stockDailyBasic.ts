import axios from 'axios'
import type { ApiResponse } from './stock'

const apiClient = axios.create({
  baseURL: '',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/** 分页响应结构 */
export interface PageResult<T> {
  list: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
}

/** 股票每日指标数据 */
export interface StockDailyBasic {
  tsCode: string
  stockName?: string
  tradeDate: string
  close?: number
  turnoverRate?: number
  turnoverRateF?: number
  volumeRatio?: number
  pe?: number
  peTtm?: number
  pb?: number
  ps?: number
  psTtm?: number
  dvRatio?: number
  dvTtm?: number
  totalShare?: number
  floatShare?: number
  freeShare?: number
  totalMv?: number
  circMv?: number
}

function parsePageResponse<T>(res: { data: ApiResponse<T[]> }): PageResult<T> {
  const data = res.data
  return {
    list: Array.isArray(data.data) ? data.data : [],
    total: (data as any).total ?? 0,
    pageNum: (data as any).pageNum ?? 1,
    pageSize: (data as any).pageSize ?? 20,
    pages: (data as any).pages ?? 0
  }
}

/** 1. 按股票和日期查询单日指标 */
export async function getStockDailyBasicByCodeAndDate(tsCode: string, tradeDate: string): Promise<StockDailyBasic | null> {
  try {
    const res = await apiClient.get<ApiResponse<StockDailyBasic>>(`/api/stock-daily-basic/${tsCode}/${tradeDate}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询单日指标失败:', err)
    return null
  }
}

/** 2. 按股票查询全部指标 */
export async function getStockDailyBasicByCode(tsCode: string): Promise<{ list: StockDailyBasic[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<StockDailyBasic[]>>(`/api/stock-daily-basic/ts-code/${tsCode}`)
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('查询股票历史指标失败:', err)
    return { list: [], total: 0 }
  }
}

/** 3. 按交易日期查询全市场指标 */
export async function getStockDailyBasicByTradeDate(
  tradeDate: string,
  pageNum: number = 1,
  pageSize: number = 100
): Promise<PageResult<StockDailyBasic>> {
  try {
    const res = await apiClient.get<ApiResponse<StockDailyBasic[]>>(`/api/stock-daily-basic/trade-date/${tradeDate}`, {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('按日期查询指标失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 100, pages: 0 }
  }
}

/** 4. 按日期范围查询 */
export async function getStockDailyBasicByRange(
  tsCode: string,
  startDate: string,
  endDate: string
): Promise<{ list: StockDailyBasic[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<StockDailyBasic[]>>('/api/stock-daily-basic/range', {
      params: { tsCode, startDate, endDate }
    })
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('按范围查询指标失败:', err)
    return { list: [], total: 0 }
  }
}

/** 5. 查询最新指标 */
export async function getStockDailyBasicLatest(tsCode: string): Promise<StockDailyBasic | null> {
  try {
    const res = await apiClient.get<ApiResponse<StockDailyBasic>>(`/api/stock-daily-basic/latest/${tsCode}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询最新指标失败:', err)
    return null
  }
}
