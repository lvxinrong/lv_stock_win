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

/** 涨跌停记录 */
export interface LimitListRecord {
  tradeDate: string
  tsCode: string
  name?: string
  price?: number
  pctChg?: number
  openNum?: number
  luDesc?: string
  limitType?: string
  tag?: string
  status?: string
  limitOrder?: number
  limitAmount?: number
  turnoverRate?: number
  freeFloat?: number
  luLimitOrder?: number
  limitUpSucRate?: number
  turnover?: number
  marketType?: string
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

/** 1. 按交易日期和股票查询单日单股 */
export async function getLimitListByDateAndCode(tradeDate: string, tsCode: string): Promise<LimitListRecord | null> {
  try {
    const res = await apiClient.get<ApiResponse<LimitListRecord>>(`/api/limit-list/${tradeDate}/${tsCode}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询涨跌停详情失败:', err)
    return null
  }
}

/** 2. 按交易日期查询全部涨跌停（分页） */
export async function getLimitListByTradeDate(
  tradeDate: string,
  pageNum: number = 1,
  pageSize: number = 50
): Promise<PageResult<LimitListRecord>> {
  try {
    const res = await apiClient.get<ApiResponse<LimitListRecord[]>>(`/api/limit-list/trade-date/${tradeDate}`, {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('按日期查询涨跌停失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 50, pages: 0 }
  }
}

/** 3. 按股票查询历史涨跌停（分页） */
export async function getLimitListByCode(
  tsCode: string,
  pageNum: number = 1,
  pageSize: number = 20
): Promise<PageResult<LimitListRecord>> {
  try {
    const res = await apiClient.get<ApiResponse<LimitListRecord[]>>(`/api/limit-list/ts-code/${tsCode}`, {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('查询个股涨跌停历史失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 }
  }
}

/** 4. 按类型筛选（涨停池/跌停池）（分页） */
export async function getLimitListByType(
  tradeDate: string,
  limitType: string,
  pageNum: number = 1,
  pageSize: number = 50
): Promise<PageResult<LimitListRecord>> {
  try {
    const res = await apiClient.get<ApiResponse<LimitListRecord[]>>('/api/limit-list/limit-type', {
      params: { tradeDate, limitType, pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('按类型筛选涨跌停失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 50, pages: 0 }
  }
}
