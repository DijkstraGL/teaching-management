<template>
  <div>
    <el-alert v-if="error" title="加载失败，请确认后端服务已启动" type="error" show-icon :closable="false" style="margin-bottom: 16px" />
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon teachers"><el-icon size="32"><User /></el-icon></div>
          <div class="stat-num">{{ overview.teacherCount }}</div>
          <div class="stat-label">教师总数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num">{{ titleDistribution.length }}</div>
          <div class="stat-label">职称类别数</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num">{{ courseCount.length }}</div>
          <div class="stat-label">授课教师数</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>教师职称分布</template>
          <div v-if="titleDistribution.length" class="donut-chart">
            <div class="donut" :style="{ background: titleConicGradient }"></div>
            <div class="donut-legend">
              <div v-for="(item, i) in titleDistribution" :key="item.name" class="legend-item">
                <span class="legend-dot" :style="{ background: titleColor(item.name) }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}人 ({{ titlePct(item.value) }}%)</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>教师关联课程数排行</template>
          <el-table :data="courseCount" size="small" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="教师姓名" />
            <el-table-column prop="value" label="关联课程数" sortable />
            <el-table-column label="评级">
              <template #default="{ row }">
                <el-tag :type="row.value >= 2 ? 'success' : row.value >= 1 ? 'warning' : 'info'" size="small">
                  {{ row.value >= 2 ? '多课' : row.value >= 1 ? '单课' : '无课' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!courseCount.length" description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { User } from '@element-plus/icons-vue'
import { get } from '../../utils/request.js'

const overview = ref({ teacherCount: 0 })
const titleDistribution = ref([])
const courseCount = ref([])
const error = ref(false)

const titleColorMap = { '教授': '#409eff', '副教授': '#67c23a', '讲师': '#e6a23c' }
function titleColor(name) { return titleColorMap[name] || '#909399' }

const totalTitle = computed(() => {
  const sum = titleDistribution.value.reduce((s, i) => s + (i.value || 0), 0)
  return sum || 1
})
function titlePct(value) { return Math.round(value * 100 / totalTitle.value) }

const titleConicGradient = computed(() => {
  let cumulative = 0
  const segments = titleDistribution.value.map(item => {
    const pct = titlePct(item.value)
    const start = cumulative
    cumulative += pct
    return `${titleColor(item.name)} ${start}% ${cumulative}%`
  })
  return `conic-gradient(${segments.join(', ')})`
})

onMounted(async () => {
  try {
    overview.value = await get('/statistics/teacher/overview')
    titleDistribution.value = await get('/statistics/teacher/title-distribution')
    courseCount.value = await get('/statistics/teacher/course-count')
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
.stat-icon.teachers { background: #67c23a; }
.stat-num { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }

.donut-chart { display: flex; align-items: center; gap: 30px; }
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
.legend-label { font-size: 13px; color: #606266; min-width: 50px; }
.legend-value { font-size: 13px; color: #909399; margin-left: auto; }
</style>
