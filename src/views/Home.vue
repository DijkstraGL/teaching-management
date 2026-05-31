<template>
  <div class="home">
    <div class="home-bg"></div>
    <div class="home-content">
      <div class="hero">
        <div class="hero-icon">
          <el-icon size="56"><School /></el-icon>
        </div>
        <h1 class="hero-title">教学管理系统</h1>
        <p class="hero-sub">智能化教学数据管理平台，高效管理学生、教师、课程与成绩</p>
        <div class="hero-actions">
          <el-button v-if="loggedIn" type="primary" size="large" round @click="goDashboard">
            进入系统
          </el-button>
          <el-button v-else type="primary" size="large" round @click="goLogin">
            立即登录
          </el-button>
        </div>
      </div>

      <div class="features">
        <div class="feature-card" v-for="item in features" :key="item.title">
          <div class="feature-icon" :style="{ background: item.color }">
            <el-icon size="28"><component :is="item.icon" /></el-icon>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>

      <div class="stats-preview" v-if="stats">
        <div class="stat-item" v-for="item in statsItems" :key="item.label">
          <span class="stat-num">{{ item.value }}</span>
          <span class="stat-label">{{ item.label }}</span>
        </div>
      </div>

      <p class="footer">Copyright © 2025 教学管理系统</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { School, User, Calendar, Trophy } from '@element-plus/icons-vue'
import { isLoggedIn, removeToken } from '../utils/auth.js'
import { get } from '../utils/request.js'

const router = useRouter()
const loggedIn = ref(false)
const stats = ref(null)

const features = [
  { title: '学生管理', desc: '学生信息录入、查询与维护', icon: User, color: '#409eff' },
  { title: '教师管理', desc: '教师档案与课程分配', icon: School, color: '#67c23a' },
  { title: '成绩管理', desc: '成绩录入与统计分析', icon: Trophy, color: '#e6a23c' },
  { title: '考勤管理', desc: '出勤记录与考勤统计', icon: Calendar, color: '#f56c6c' },
]

const statsItems = reactive([
  { label: '学生总数', value: '—' },
  { label: '教师总数', value: '—' },
  { label: '课程总数', value: '—' },
  { label: '出勤率', value: '—' },
])

function goDashboard() {
  router.push('/dashboard')
}
function goLogin() {
  router.push('/login')
}

onMounted(async () => {
  loggedIn.value = isLoggedIn()
  if (loggedIn.value) {
    try {
      const data = await get('/dashboard/stats')
      stats.value = data
      statsItems[0].value = data.studentCount ?? '—'
      statsItems[1].value = data.teacherCount ?? '—'
      statsItems[2].value = data.courseCount ?? '—'
      statsItems[3].value = (data.attendanceRate ?? '—') + '%'
    } catch {
      // Token 可能已过期，清除登录状态
      stats.value = null
      loggedIn.value = false
      removeToken()
    }
  }
})
</script>

<style scoped>
.home {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  position: relative; overflow: hidden;
}
.home-bg {
  position: fixed; inset: 0; z-index: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
}
.home-bg::before {
  content: ''; position: absolute; inset: 0;
  background: radial-gradient(circle at 20% 80%, rgba(255,255,255,0.08) 0%, transparent 50%),
              radial-gradient(circle at 80% 20%, rgba(255,255,255,0.06) 0%, transparent 50%);
}
.home-content {
  position: relative; z-index: 1; width: 100%; max-width: 900px;
  padding: 60px 20px; text-align: center;
}

.hero { margin-bottom: 60px; animation: fadeInUp 0.8s ease; }
.hero-icon {
  width: 100px; height: 100px; margin: 0 auto 24px; border-radius: 28px;
  background: rgba(255,255,255,0.18); display: flex; align-items: center;
  justify-content: center; color: #fff; backdrop-filter: blur(10px);
}
.hero-title { font-size: 40px; font-weight: 700; color: #fff; margin-bottom: 12px; letter-spacing: 2px; }
.hero-sub { font-size: 17px; color: rgba(255,255,255,0.8); margin-bottom: 32px; }
.hero-actions { display: flex; justify-content: center; gap: 16px; }
.hero-actions .el-button--primary {
  --el-button-bg-color: rgba(255,255,255,0.2);
  --el-button-border-color: rgba(255,255,255,0.3);
  --el-button-hover-bg-color: rgba(255,255,255,0.35);
  --el-button-hover-border-color: rgba(255,255,255,0.5);
  padding: 12px 40px; font-size: 16px;
}

.features {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px;
  margin-bottom: 48px; animation: fadeInUp 1s ease 0.2s both;
}
.feature-card {
  background: rgba(255,255,255,0.12); backdrop-filter: blur(12px);
  border-radius: 16px; padding: 28px 16px; transition: transform 0.3s, background 0.3s;
}
.feature-card:hover { transform: translateY(-6px); background: rgba(255,255,255,0.2); }
.feature-icon {
  width: 60px; height: 60px; border-radius: 16px; display: flex;
  align-items: center; justify-content: center; margin: 0 auto 14px; color: #fff;
}
.feature-card h3 { font-size: 16px; color: #fff; margin-bottom: 6px; font-weight: 600; }
.feature-card p { font-size: 13px; color: rgba(255,255,255,0.7); line-height: 1.5; }

.stats-preview {
  display: flex; justify-content: center; gap: 48px; margin-bottom: 48px;
  animation: fadeInUp 1s ease 0.4s both;
}
.stat-item { display: flex; flex-direction: column; }
.stat-num { font-size: 28px; font-weight: 700; color: #fff; }
.stat-label { font-size: 13px; color: rgba(255,255,255,0.65); margin-top: 4px; }

.footer { font-size: 13px; color: rgba(255,255,255,0.45); padding-top: 20px; }

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

@media (max-width: 768px) {
  .hero-title { font-size: 28px; }
  .features { grid-template-columns: repeat(2, 1fr); }
  .stats-preview { gap: 24px; flex-wrap: wrap; }
}
</style>
