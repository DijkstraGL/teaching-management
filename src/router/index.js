import { createRouter, createWebHashHistory } from 'vue-router'
import { isLoggedIn, getToken, removeToken, isTokenVerified, markTokenVerified } from '../utils/auth.js'
import { BASE_URL } from '../utils/request.js'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { title: '首页' },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '',
    component: () => import('../layouts/SidebarLayout.vue'),
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '仪表盘' } },
      { path: 'statistics/teacher', name: 'TeacherStatistics', component: () => import('../views/statistics/TeacherStatistics.vue'), meta: { title: '教师信息统计' } },
      { path: 'statistics/student', name: 'StudentStatistics', component: () => import('../views/statistics/StudentStatistics.vue'), meta: { title: '学生信息统计' } },
      { path: 'statistics/log', name: 'LogStatistics', component: () => import('../views/statistics/LogStatistics.vue'), meta: { title: '日志信息统计' } },
      { path: 'students', name: 'StudentManage', component: () => import('../views/StudentManage.vue'), meta: { title: '学生管理' } },
      { path: 'teacher-course', name: 'TeacherCourse', component: () => import('../views/TeacherCourse.vue'), meta: { title: '教师与课程' } },
      { path: 'scores', name: 'ScoreManage', component: () => import('../views/ScoreManage.vue'), meta: { title: '成绩管理' } },
      { path: 'attendance', name: 'AttendanceManage', component: () => import('../views/AttendanceManage.vue'), meta: { title: '考勤管理' } },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('../views/NotFound.vue'), meta: { title: '404' } },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  // 首页和登录页不需要登录
  if (to.path !== '/login' && to.path !== '/' && !isLoggedIn()) {
    next('/login')
    return
  }

  if (to.path === '/login' && isLoggedIn()) {
    next('/dashboard')
    return
  }

  if (to.path !== '/login' && to.path !== '/' && isLoggedIn() && !isTokenVerified()) {
    try {
      const res = await fetch(`${BASE_URL}/auth/verify`, {
        headers: { 'Authorization': `Bearer ${getToken()}` },
      })
      const data = await res.json()
      if (data.code !== 200) {
        removeToken()
        next('/login')
        return
      }
      markTokenVerified()
    } catch {
      // 后端不可达时不标记已验证，下次导航会重试验证；
      // 不阻塞用户——具体 API 调用会通过 request.js 处理 401
    }
  }

  next()
})

export default router
