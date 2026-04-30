import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layouts/Layout.vue'
import StockBasicList from '@/views/StockBasicList.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/stock-basic',
      children: [
        {
          path: 'stock-basic',
          name: 'StockBasic',
          component: StockBasicList,
          meta: { title: '股票基础信息', icon: 'TrendCharts' }
        },
        {
          path: 'trade-cal',
          name: 'TradeCal',
          component: () => import('@/views/TradeCalView.vue'),
          meta: { title: '交易日历', icon: 'Calendar' }
        },
        {
          path: 'stock-daily',
          name: 'StockDaily',
          component: () => import('@/views/StockDailyView.vue'),
          meta: { title: '每日行情', icon: 'DataLine' }
        },
        {
          path: 'stock-daily-basic',
          name: 'StockDailyBasic',
          component: () => import('@/views/StockDailyBasicView.vue'),
          meta: { title: '每日指标', icon: 'PieChart' }
        },
        {
          path: 'limit-list',
          name: 'LimitList',
          component: () => import('@/views/LimitListView.vue'),
          meta: { title: '涨跌停列表', icon: 'Top' }
        },
        {
          path: 'index-basic',
          name: 'IndexBasic',
          component: () => import('@/views/IndexBasicView.vue'),
          meta: { title: '指数基础', icon: 'Grid' }
        },
        {
          path: 'index-daily',
          name: 'IndexDaily',
          component: () => import('@/views/IndexDailyView.vue'),
          meta: { title: '指数行情', icon: 'DataLine' }
        }
      ]
    },
    {
      path: '/analysis',
      redirect: '/stock-basic'
    },
    {
      path: '/strategy',
      redirect: '/stock-basic'
    }
  ]
})

export default router
