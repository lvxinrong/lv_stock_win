<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  TrendCharts,
  Menu as IconMenu,
  Fold,
  Expand,
  Monitor,
  DataLine,
  Document,
  User,
  Calendar,
  PieChart,
  Top,
  Grid
} from '@element-plus/icons-vue'

const route = useRoute()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const menuItems = [
  { index: '/stock-basic', title: '股票基础信息', icon: TrendCharts },
  { index: '/trade-cal', title: '交易日历', icon: Calendar },
  { index: '/stock-daily', title: '每日行情', icon: DataLine },
  { index: '/stock-daily-basic', title: '每日指标', icon: PieChart },
  { index: '/limit-list', title: '涨跌停列表', icon: Top },
  { index: '/index-basic', title: '指数基础', icon: Grid },
  { index: '/index-daily', title: '指数行情', icon: DataLine }
]
</script>

<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="sidebar">
      <div class="logo">
        <el-icon class="logo-icon"><DataLine /></el-icon>
        <span v-show="!isCollapse" class="logo-text">StockView</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="#0f172a"
        text-color="#94a3b8"
        active-text-color="#ffffff"
        router
        class="sidebar-menu"
      >
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Monitor /></el-icon>
            <span>行情中心</span>
          </template>
          <el-menu-item
            v-for="item in menuItems"
            :key="item.index"
            :index="item.index"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/analysis">
          <el-icon><Document /></el-icon>
          <template #title>分析报告</template>
        </el-menu-item>

        <el-menu-item index="/strategy">
          <el-icon><IconMenu /></el-icon>
          <template #title>策略结果</template>
        </el-menu-item>
      </el-menu>

      <div class="collapse-btn" @click="toggleCollapse">
        <el-icon><Fold v-if="!isCollapse" /><Expand v-else /></el-icon>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部 Header -->
      <el-header class="main-header">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>行情中心</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title || '股票基础信息' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag type="success" effect="dark">实时数据</el-tag>
          <el-avatar :size="32" src="" class="user-avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
        </div>
      </el-header>

      <!-- 内容 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.sidebar {
  background: #0f172a;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  position: relative;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  color: #fff;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 1px;
}

.logo-icon {
  font-size: 28px;
  color: #3b82f6;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
  background: #0f172a;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.15) 0%, transparent 100%);
  border-right: 3px solid #3b82f6;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.05);
}

.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  cursor: pointer;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.3s;
}

.collapse-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.05);
}

.main-header {
  background: #ffffff;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  height: 64px;
}

.breadcrumb :deep(.el-breadcrumb__item) {
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-avatar {
  background: #3b82f6;
  color: #fff;
}

.main-content {
  background: #f1f5f9;
  padding: 24px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
