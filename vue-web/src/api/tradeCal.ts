import axios from 'axios'
import type { ApiResponse } from './stock'

const apiClient = axios.create({
  baseURL: '',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/** 交易日历记录 */
export interface TradeCalRecord {
  exchange: string
  calDate: string
  isOpen: number
  pretradeDate?: string
}

/** 按交易所查询全部交易日历 */
export async function getTradeCalByExchange(exchange: string): Promise<{ list: TradeCalRecord[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<TradeCalRecord[]>>(`/api/trade-cal/exchange/${exchange}`)
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('获取交易日历失败:', err)
    return { list: [], total: 0 }
  }
}

/** 按月查询交易日历 */
export async function getTradeCalByMonth(exchange: string, month: string): Promise<{ list: TradeCalRecord[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<TradeCalRecord[]>>('/api/trade-cal/month', {
      params: { exchange, month }
    })
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('按月查询交易日历失败:', err)
    return { list: [], total: 0 }
  }
}

/** 按日期范围查询 */
export async function getTradeCalByRange(
  exchange: string,
  startDate: string,
  endDate: string
): Promise<{ list: TradeCalRecord[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<TradeCalRecord[]>>('/api/trade-cal/range', {
      params: { exchange, startDate, endDate }
    })
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('按范围查询交易日历失败:', err)
    return { list: [], total: 0 }
  }
}

/** 查询仅交易日 */
export async function getTradeCalOpenDays(
  exchange: string,
  startDate: string,
  endDate: string
): Promise<{ list: TradeCalRecord[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<TradeCalRecord[]>>('/api/trade-cal/open-days', {
      params: { exchange, startDate, endDate }
    })
    return {
      list: Array.isArray(res.data.data) ? res.data.data : [],
      total: res.data.total ?? 0
    }
  } catch (err) {
    console.error('查询交易日失败:', err)
    return { list: [], total: 0 }
  }
}

/** 按交易所和日期查询单日 */
export async function getTradeCalByDate(exchange: string, calDate: string): Promise<TradeCalRecord | null> {
  try {
    const res = await apiClient.get<ApiResponse<TradeCalRecord>>(`/api/trade-cal/${exchange}/${calDate}`)
    return res.data.data ?? null
  } catch (err) {
    console.error('查询单日交易日历失败:', err)
    return null
  }
}

/** Date 转 yyyyMMdd */
export function dateToStr(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}${m}${d}`
}

/** yyyyMMdd 转 yyyy-MM-dd */
export function formatCalDate(dateStr?: string): string {
  if (!dateStr || dateStr.length !== 8) return dateStr || '-'
  return `${dateStr.slice(0, 4)}-${dateStr.slice(4, 6)}-${dateStr.slice(6, 8)}`
}

/** Date 转 yyyyMM */
export function monthToStr(date: Date): string {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  return `${y}${m}`
}
