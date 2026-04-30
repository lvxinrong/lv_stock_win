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

/** 指数每日行情数据 */
export interface IndexDaily {
  tsCode: string
  tradeDate: string
  open?: number
  high?: number
  low?: number
  close?: number
  preClose?: number
  change?: number
  pctChg?: number
  vol?: number
  amount?: number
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

/** 1. 按指数和日期查询单日 */
export async function getIndexDailyByCodeAndDate(tsCode: string, tradeDate: string): Promise<IndexDaily | null> {
  try {
    const res = await apiClient.get<ApiResponse<IndexDaily>>(`/api/index-daily/${tsCode}/${tradeDate}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询指数单日行情失败:', err)
    return null
  }
}

/** 2. 按指数查询全部历史行情（分页） */
export async function getIndexDailyByCode(
  tsCode: string,
  pageNum: number = 1,
  pageSize: number = 20
): Promise<PageResult<IndexDaily>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexDaily[]>>(`/api/index-daily/ts-code/${tsCode}`, {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('查询指数历史行情失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 }
  }
}

/** 3. 按交易日期查询全市场行情（分页） */
export async function getIndexDailyByTradeDate(
  tradeDate: string,
  pageNum: number = 1,
  pageSize: number = 100
): Promise<PageResult<IndexDaily>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexDaily[]>>(`/api/index-daily/trade-date/${tradeDate}`, {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('按日期查询指数行情失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 100, pages: 0 }
  }
}

/** 4. 按日期范围查询（分页） */
export async function getIndexDailyByRange(
  tsCode: string,
  startDate: string,
  endDate: string,
  pageNum: number = 1,
  pageSize: number = 20
): Promise<PageResult<IndexDaily>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexDaily[]>>('/api/index-daily/range', {
      params: { tsCode, startDate, endDate, pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('按范围查询指数行情失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 }
  }
}

/** 5. 查询最新行情 */
export async function getIndexDailyLatest(tsCode: string): Promise<IndexDaily | null> {
  try {
    const res = await apiClient.get<ApiResponse<IndexDaily>>(`/api/index-daily/latest/${tsCode}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询指数最新行情失败:', err)
    return null
  }
}
