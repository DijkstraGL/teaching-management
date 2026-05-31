<template>
  <div>
    <el-alert v-if="error" title="加载失败，请确认后端服务已启动" type="error" show-icon :closable="false" style="margin-bottom: 16px" />
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon today"><el-icon size="32"><Clock /></el-icon></div>
          <div class="stat-num">{{ overview.todayCount }}</div>
          <div class="stat-label">今日操作数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon week"><el-icon size="32"><Calendar /></el-icon></div>
          <div class="stat-num">{{ overview.weekCount }}</div>
          <div class="stat-label">本周操作数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon total"><el-icon size="32"><Document /></el-icon></div>
          <div class="stat-num">{{ overview.totalCount }}</div>
          <div class="stat-label">总操作数</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>操作模块分布</template>
          <div v-if="moduleDistribution.length" class="donut-chart">
            <div class="donut" :style="{ background: moduleConicGradient }"></div>
            <div class="donut-legend">
              <div v-for="item in moduleDistribution" :key="item.name" class="legend-item">
                <span class="legend-dot" :style="{ background: moduleColor(item.name) }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}次 ({{ pct(item.value, totalModule) }}%)</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>操作类型分布</template>
          <div v-if="actionDistribution.length" class="donut-chart">
            <div class="donut" :style="{ background: actionConicGradient }"></div>
            <div class="donut-legend">
              <div v-for="item in actionDistribution" :key="item.name" class="legend-item">
                <span class="legend-dot" :style="{ background: actionColor(item.name) }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}次 ({{ pct(item.value, totalAction) }}%)</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>每日操作趋势（近7日）</template>
          <div class="bar-chart">
            <div v-for="item in dailyTrend" :key="item.name" class="bar-item">
              <div class="bar-label date">{{ item.name }}</div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: pct(item.value, dailyTrendMax) + '%', background: '#409eff' }"></div>
              </div>
              <div class="bar-count">{{ item.value }}次</div>
            </div>
          </div>
          <el-empty v-if="!dailyTrend.length" description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>用户操作排行</template>
          <el-table :data="userStats" size="small" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="用户" />
            <el-table-column prop="value" label="操作次数" sortable />
          </el-table>
          <el-empty v-if="!userStats.length" description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>最近操作记录</template>
          <el-table :data="recentLogs" size="small" style="width: 100%">
            <el-table-column prop="createTime" label="时间" width="160" />
            <el-table-column prop="username" label="用户" width="80" />
            <el-table-column prop="module" label="模块" width="100" />
            <el-table-column prop="action" label="操作" width="80">
              <template #default="{ row }">
                <el-tag :type="actionTagType(row.action)" size="small">{{ row.action }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="ip" label="IP" width="140" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Clock, Calendar, Document } from '@element-plus/icons-vue'
import { get } from '../../utils/request.js'

const overview = ref({ todayCount: 0, weekCount: 0, totalCount: 0 })
const moduleDistribution = ref([])
const actionDistribution = ref([])
const userStats = ref([])
const dailyTrend = ref([])
const recentLogs = ref([])
const error = ref(false)

const moduleColors = {}
const colorPool = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#b37feb', '#36cfc9']
function moduleColor(name) {
  if (!moduleColors[name]) moduleColors[name] = colorPool[Object.keys(moduleColors).length % colorPool.length]
  return moduleColors[name]
}
const actionConfig = {
  '新增': { color: '#67c23a', tagType: 'success' },
  '修改': { color: '#409eff', tagType: 'primary' },
  '删除': { color: '#f56c6c', tagType: 'danger' },
  '登录': { color: '#e6a23c', tagType: 'warning' },
}
function actionColor(name) { return actionConfig[name]?.color || '#909399' }
function actionTagType(name) { return actionConfig[name]?.tagType || 'info' }
function pct(value, total) {
  if (!total) return 0
  return Math.round(value * 100 / total)
}

const totalModule = computed(() => moduleDistribution.value.reduce((s, i) => s + (i.value || 0), 0))
const totalAction = computed(() => actionDistribution.value.reduce((s, i) => s + (i.value || 0), 0))
const dailyTrendMax = computed(() => Math.max(...dailyTrend.value.map(i => i.value), 1) || 1)

const moduleConicGradient = computed(() => {
  let cum = 0
  const segs = moduleDistribution.value.map(item => {
    const p = pct(item.value, totalModule.value)
    const s = cum; cum += p
    return `${moduleColor(item.name)} ${s}% ${cum}%`
  })
  return `conic-gradient(${segs.join(', ')})`
})

const actionConicGradient = computed(() => {
  let cum = 0
  const segs = actionDistribution.value.map(item => {
    const p = pct(item.value, totalAction.value)
    const s = cum; cum += p
    return `${actionColor(item.name)} ${s}% ${cum}%`
  })
  return `conic-gradient(${segs.join(', ')})`
})

onMounted(async () => {
  try {
    overview.value = await get('/statistics/log/overview')
    moduleDistribution.value = await get('/statistics/log/module-distribution')
    actionDistribution.value = await get('/statistics/log/action-distribution')
    userStats.value = await get('/statistics/log/user-stats')
    dailyTrend.value = await get('/statistics/log/daily-trend?days=7')
    recentLogs.value = await get('/statistics/log/recent?limit=20')
  } catch {
    error.value = true
  }
})
</script>

<style scoped>
.stat-card { cursor: default; }
.stat-card :deep(.el-card__body) {
  display: flex; flex-direction: column; align-items: center; padding: 24px;
}
.stat-icon {
  width: 56px; height: 56px; border-radius: 12px; display: flex;
  align-items: center; justify-content: center; margin-bottom: 12px; color: #fff;
}
.stat-icon.today { background: #409eff; }
.stat-icon.week { background: #67c23a; }
.stat-icon.total { background: #e6a23c; }
.stat-num { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }

.donut-chart { display: flex; align-items: center; gap: 24px; }
.donut {
  width: 180px; height: 180px; min-width: 180px;
  border-radius: 50%;
  position: relative;
}
.donut::after {
  content: ''; position: absolute; top: 50%; left: 50%;
  transform: translate(-50%, -50%);
  width: 90px; height: 90px; background: #fff; border-radius: 50%;
}
.donut-legend { flex: 1; }
.legend-item { display: flex; align-items: center; margin-bottom: 10px; gap: 8px; }
.legend-dot { width: 12px; height: 12px; border-radius: 3px; flex-shrink: 0; }
.legend-label { font-size: 13px; color: #606266; min-width: 60px; }
.legend-value { font-size: 13px; color: #909399; margin-left: auto; }

.bar-item { display: flex; align-items: center; margin-bottom: 12px; }
.bar-label { width: 90px; font-size: 13px; color: #606266; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.bar-label.date { width: 90px; }
.bar-track { flex: 1; height: 18px; background: #f0f2f5; border-radius: 9px; margin: 0 10px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 9px; transition: width 0.6s; }
.bar-count { width: 44px; font-size: 13px; color: #909399; text-align: right; }
</style>
