<template>
  <el-container class="layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <span>教学管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-sub-menu index="/statistics">
          <template #title>
            <el-icon><TrendCharts /></el-icon>
            <span>数据统计信息</span>
          </template>
          <el-menu-item index="/statistics/teacher">
            <span>教师信息统计</span>
          </el-menu-item>
          <el-menu-item index="/statistics/student">
            <span>学生信息统计</span>
          </el-menu-item>
          <el-menu-item index="/statistics/log">
            <span>日志信息统计</span>
          </el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/students">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher-course">
          <el-icon><School /></el-icon>
          <span>教师与课程</span>
        </el-menu-item>
        <el-menu-item index="/scores">
          <el-icon><Trophy /></el-icon>
          <span>成绩管理</span>
        </el-menu-item>
        <el-menu-item index="/attendance">
          <el-icon><Calendar /></el-icon>
          <span>考勤管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="header-title">{{ $route.meta.title }}</span>
        <div class="header-right">
          <span class="user-name">{{ username }}</span>
          <el-button text @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { DataAnalysis, TrendCharts, User, School, Trophy, Calendar } from '@element-plus/icons-vue'
import { removeToken, getUser } from '../utils/auth.js'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)
const username = getUser()

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
  } catch {
    return
  }
  removeToken()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.sidebar { background-color: #304156; overflow-y: auto; }
.logo {
  height: 60px; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 18px; font-weight: bold; border-bottom: 1px solid #4a5b6c;
}
.header {
  background: #fff; display: flex; align-items: center; justify-content: space-between;
  border-bottom: 1px solid #e6e6e6; padding: 0 20px; height: 50px;
}
.header-title { font-size: 16px; font-weight: 500; color: #303133; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-name { font-size: 14px; color: #606266; }
.main-content { background: #f0f2f5; padding: 20px; }
</style>
