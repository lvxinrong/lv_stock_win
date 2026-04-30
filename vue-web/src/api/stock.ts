import axios from 'axios'

const apiClient = axios.create({
  baseURL: '',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/** 统一响应结构 */
export interface ApiResponse<T> {
  code: number
  data: T
  total?: number
  message?: string
}

/** 股票基础信息 */
export interface StockBasic {
  tsCode: string
  symbol?: string
  name?: string
  area?: string
  industry?: string
  cnspell?: string
  market?: string
  listDate?: string
  actName?: string
  actEntType?: string
}

// 响应拦截器：统一处理 code
apiClient.interceptors.response.use(
  (response) => {
    const res = response.data as ApiResponse<any>
    if (res.code !== 0) {
      console.error('API 错误:', res.message || '未知错误')
    }
    return response
  },
  (error) => {
    console.error('请求失败:', error)
    return Promise.reject(error)
  }
)

/** 1. 获取全量股票基础信息列表 */
export async function getStockBasicList(): Promise<{ list: StockBasic[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<StockBasic[]>>('/api/stock-basic/list')
    const data = res.data
    return {
      list: Array.isArray(data.data) ? data.data : [],
      total: data.total ?? 0
    }
  } catch (err) {
    console.error('获取股票基础信息失败:', err)
    return { list: [], total: 0 }
  }
}

/** 2. 按 TS 代码查询单只股票 */
export async function getStockBasicByCode(tsCode: string): Promise<StockBasic | null> {
  try {
    const res = await apiClient.get<ApiResponse<StockBasic>>(`/api/stock-basic/${tsCode}`)
    return res.data.data ?? null
  } catch (err) {
    console.error(`查询股票 ${tsCode} 失败:`, err)
    return null
  }
}

/** 3. 关键词搜索（名称或 TS 代码） */
export async function searchStockBasic(keyword: string): Promise<{ list: StockBasic[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<StockBasic[]>>('/api/stock-basic/search', {
      params: { keyword }
    })
    const data = res.data
    return {
      list: Array.isArray(data.data) ? data.data : [],
      total: data.total ?? 0
    }
  } catch (err) {
    console.error('搜索股票失败:', err)
    return { list: [], total: 0 }
  }
}

/** 4. 按行业筛选 */
export async function getStockBasicByIndustry(industry: string): Promise<{ list: StockBasic[]; total: number }> {
  try {
    const res = await apiClient.get<ApiResponse<StockBasic[]>>('/api/stock-basic/industry', {
      params: { industry }
    })
    const data = res.data
    return {
      list: Array.isArray(data.data) ? data.data : [],
      total: data.total ?? 0
    }
  } catch (err) {
    console.error(`按行业 ${industry} 筛选失败:`, err)
    return { list: [], total: 0 }
  }
}

/** 格式化上市日期 yyyyMMdd -> yyyy-MM-dd */
export function formatListDate(date?: string): string {
  if (!date || date.length !== 8) return date || '-'
  return `${date.slice(0, 4)}-${date.slice(4, 6)}-${date.slice(6, 8)}`
}
