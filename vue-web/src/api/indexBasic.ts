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

/** 指数基础信息 */
export interface IndexBasic {
  tsCode: string
  name?: string
  market?: string
  publisher?: string
  category?: string
  baseDate?: string
  basePoint?: number
  listDate?: string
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

/** 1. 获取全量指数基础信息列表（分页） */
export async function getIndexBasicList(
  pageNum: number = 1,
  pageSize: number = 50
): Promise<PageResult<IndexBasic>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexBasic[]>>('/api/index-basic/list', {
      params: { pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('获取指数基础信息失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 50, pages: 0 }
  }
}

/** 2. 按 TS 代码查询单条指数 */
export async function getIndexBasicByCode(tsCode: string): Promise<IndexBasic | null> {
  try {
    const res = await apiClient.get<ApiResponse<IndexBasic>>(`/api/index-basic/${tsCode}`)
    return res.data.data ?? null
  } catch (err) {
    console.error(`查询指数 ${tsCode} 失败:`, err)
    return null
  }
}

/** 3. 关键词搜索（分页） */
export async function searchIndexBasic(
  keyword: string,
  pageNum: number = 1,
  pageSize: number = 20
): Promise<PageResult<IndexBasic>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexBasic[]>>('/api/index-basic/search', {
      params: { keyword, pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error('搜索指数失败:', err)
    return { list: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 }
  }
}

/** 4. 按市场类型筛选（分页） */
export async function getIndexBasicByMarket(
  market: string,
  pageNum: number = 1,
  pageSize: number = 50
): Promise<PageResult<IndexBasic>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexBasic[]>>('/api/index-basic/market', {
      params: { market, pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error(`按市场 ${market} 筛选失败:`, err)
    return { list: [], total: 0, pageNum: 1, pageSize: 50, pages: 0 }
  }
}

/** 5. 按指数类别筛选（分页） */
export async function getIndexBasicByCategory(
  category: string,
  pageNum: number = 1,
  pageSize: number = 50
): Promise<PageResult<IndexBasic>> {
  try {
    const res = await apiClient.get<ApiResponse<IndexBasic[]>>('/api/index-basic/category', {
      params: { category, pageNum, pageSize }
    })
    return parsePageResponse(res)
  } catch (err) {
    console.error(`按类别 ${category} 筛选失败:`, err)
    return { list: [], total: 0, pageNum: 1, pageSize: 50, pages: 0 }
  }
}
