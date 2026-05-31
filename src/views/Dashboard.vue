<template>
  <div>
    <el-alert v-if="error" title="加载失败，请确认后端服务已启动" type="error" show-icon :closable="false" style="margin-bottom: 16px" />
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon students"><el-icon size="32"><User /></el-icon></div>
          <div class="stat-num">{{ stats.studentCount }}</div>
          <div class="stat-label">学生总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon teachers"><el-icon size="32"><School /></el-icon></div>
          <div class="stat-num">{{ stats.teacherCount }}</div>
          <div class="stat-label">教师总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon courses"><el-icon size="32"><Reading /></el-icon></div>
          <div class="stat-num">{{ stats.courseCount }}</div>
          <div class="stat-label">课程总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon attendance"><el-icon size="32"><Calendar /></el-icon></div>
          <div class="stat-num">{{ stats.attendanceRate }}%</div>
          <div class="stat-label">出勤率</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>成绩分布概览</template>
          <div class="bar-chart">
            <div v-for="item in distribution" :key="item.label" class="bar-item">
              <div class="bar-label">{{ item.label }}</div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: item.pct + '%', background: colorMap[item.label] }"></div>
              </div>
              <div class="bar-count">{{ item.count }}人</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>课程平均分排名</template>
          <el-table :data="courseAvgs" size="small" style="width: 100%">
            <el-table-column prop="course" label="课程" />
            <el-table-column prop="avg" label="平均分" sortable />
            <el-table-column label="评级">
              <template #default="{ row }">
                <el-tag :type="row.avg >= 85 ? 'success' : row.avg >= 75 ? 'warning' : 'danger'" size="small">
                  {{ row.avg >= 85 ? '优秀' : row.avg >= 75 ? '良好' : '一般' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, School, Reading, Calendar } from '@element-plus/icons-vue'
import { get } from '../utils/request.js'

const colorMap = { '90-100': '#67c23a', '80-89': '#409eff', '70-79': '#e6a23c', '60-69': '#f56c6c', '<60': '#909399' }

const stats = ref({ studentCount: 0, teacherCount: 0, courseCount: 0, attendanceRate: 0 })
const distribution = ref([])
const courseAvgs = ref([])
const error = ref(false)

onMounted(async () => {
  try {
    stats.value = await get('/dashboard/stats')
    distribution.value = await get('/dashboard/score-distribution')
    courseAvgs.value = await get('/dashboard/course-avg')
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
.stat-icon.teachers { background: #67c23a; }
.stat-icon.courses { background: #e6a23c; }
.stat-icon.attendance { background: #f56c6c; }
.stat-num { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 13px; color: #909399; margin-top: 4px; }
.bar-item { display: flex; align-items: center; margin-bottom: 12px; }
.bar-label { width: 60px; font-size: 13px; color: #606266; }
.bar-track { flex: 1; height: 18px; background: #f0f2f5; border-radius: 9px; margin: 0 10px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 9px; transition: width 0.6s; }
.bar-count { width: 40px; font-size: 13px; color: #909399; text-align: right; }
</style>
