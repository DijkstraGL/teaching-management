<template>
  <div>
    <el-alert v-if="error" title="加载失败，请确认后端服务已启动" type="error" show-icon :closable="false" style="margin-bottom: 16px" />
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon students"><el-icon size="32"><User /></el-icon></div>
          <div class="stat-num">{{ overview.studentCount }}</div>
          <div class="stat-label">学生总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num">{{ genderDistribution.length }}</div>
          <div class="stat-label">性别类别数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num">{{ classDistribution.length }}</div>
          <div class="stat-label">班级数量</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-num">{{ avgStudentsPerClass }}</div>
          <div class="stat-label">平均每班人数</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="10">
        <el-card>
          <template #header>学生性别分布</template>
          <div v-if="genderDistribution.length" class="donut-chart">
            <div class="donut" :style="{ background: genderConicGradient }"></div>
            <div class="donut-legend">
              <div v-for="item in genderDistribution" :key="item.name" class="legend-item">
                <span class="legend-dot" :style="{ background: genderColor(item.name) }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}人 ({{ genderPct(item.value) }}%)</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card>
          <template #header>班级学生分布</template>
          <el-table :data="classDistribution" size="small" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="班级名称" />
            <el-table-column prop="value" label="学生数" sortable />
            <el-table-column label="占比">
              <template #default="{ row }">
                <el-tag :type="row.value >= maxClassValue ? 'success' : 'info'" size="small">
                  {{ classPct(row.value) }}%
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!classDistribution.length" description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="10">
        <el-card>
          <template #header>成绩分布</template>
          <div v-if="scoreDistribution.length" class="donut-chart">
            <div class="donut" :style="{ background: scoreConicGradient }"></div>
            <div class="donut-legend">
              <div v-for="item in scoreDistribution" :key="item.name" class="legend-item">
                <span class="legend-dot" :style="{ background: scoreRangeColor(item.name) }"></span>
                <span class="legend-label">{{ item.name }}</span>
                <span class="legend-value">{{ item.value }}人 ({{ scorePct(item.value) }}%)</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无数据" />
        </el-card>
      </el-col>
      <el-col :span="14">
        <el-card>
          <template #header>学生平均分排行</template>
          <el-table :data="scoreRanking" size="small" style="width: 100%">
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="name" label="学生姓名" />
            <el-table-column prop="value" label="平均分" sortable />
            <el-table-column label="评级">
              <template #default="{ row }">
                <el-tag :type="row.value >= 85 ? 'success' : row.value >= 75 ? 'warning' : 'danger'" size="small">
                  {{ row.value >= 85 ? '优秀' : row.value >= 75 ? '良好' : '一般' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!scoreRanking.length" description="暂无数据" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { User } from '@element-plus/icons-vue'
import { get } from '../../utils/request.js'

const overview = ref({ studentCount: 0 })
const genderDistribution = ref([])
const classDistribution = ref([])
const scoreDistribution = ref([])
const scoreRanking = ref([])
const error = ref(false)

const totalStudents = computed(() => overview.value.studentCount || 1)

const maxClassValue = computed(() => Math.max(...classDistribution.value.map(i => i.value || 0), 0))

const avgStudentsPerClass = computed(() => {
  if (!classDistribution.value.length) return 0
  const total = classDistribution.value.reduce((s, i) => s + (i.value || 0), 0)
  return Math.round(total / classDistribution.value.length)
})

function genderColor(name) { return name === '男' ? '#409eff' : name === '女' ? '#f56c6c' : '#909399' }
function genderPct(value) { return Math.round(value * 100 / totalStudents.value) }
function classPct(value) { return Math.round(value * 100 / totalStudents.value) }

const genderConicGradient = computed(() => {
  let cum = 0
  const segs = genderDistribution.value.map(item => {
    const p = genderPct(item.value)
    const s = cum; cum += p
    return `${genderColor(item.name)} ${s}% ${cum}%`
  })
  return `conic-gradient(${segs.join(', ')})`
})

const scoreRangeColorMap = { '90-100': '#67c23a', '80-89': '#409eff', '70-79': '#e6a23c', '60-69': '#f56c6c', '<60': '#909399' }
function scoreRangeColor(name) { return scoreRangeColorMap[name] || '#909399' }

const totalScores = computed(() => {
  const s = scoreDistribution.value.reduce((acc, i) => acc + (i.value || 0), 0)
  return s || 1
})
function scorePct(value) { return Math.round(value * 100 / totalScores.value) }

const scoreConicGradient = computed(() => {
  let cum = 0
  const segs = scoreDistribution.value.map(item => {
    const p = scorePct(item.value)
    const s = cum; cum += p
    return `${scoreRangeColor(item.name)} ${s}% ${cum}%`
  })
  return `conic-gradient(${segs.join(', ')})`
})

onMounted(async () => {
  try {
    overview.value = await get('/statistics/student/overview')
    genderDistribution.value = await get('/statistics/student/gender-distribution')
    classDistribution.value = await get('/statistics/student/class-distribution')
    scoreDistribution.value = await get('/statistics/student/score-distribution')
    scoreRanking.value = await get('/statistics/student/score-ranking')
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
.stat-icon.students { background: #409eff; }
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
.legend-label { font-size: 13px; color: #606266; min-width: 50px; }
.legend-value { font-size: 13px; color: #909399; margin-left: auto; }
</style>
