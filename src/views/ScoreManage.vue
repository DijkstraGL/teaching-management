<template>
  <el-card>
    <div class="toolbar">
      <div>
        <el-select v-model="filterCourse" placeholder="按课程筛选" clearable style="width: 180px; margin-right: 12px" @change="onFilterChange">
          <el-option v-for="c in courseOptions" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="filterSemester" placeholder="按学期筛选" clearable style="width: 180px" @change="onFilterChange">
          <el-option v-for="s in semesterOptions" :key="s" :label="s" :value="s" />
        </el-select>
      </div>
      <el-button type="primary" @click="openDialog(null)">录入成绩</el-button>
    </div>

    <el-table :data="data" stripe border style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="student" label="学生" width="100" />
      <el-table-column prop="course" label="课程" width="150" />
      <el-table-column prop="score" label="成绩" width="100" sortable>
        <template #default="{ row }">
          <el-tag :type="row.score >= 90 ? 'success' : row.score >= 60 ? '' : 'danger'" size="small">
            {{ row.score }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="semester" label="学期" width="140" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-if="total > 0" style="margin-top: 16px; justify-content: flex-end"
      v-model:current-page="page" v-model:page-size="pageSize"
      :total="total" :page-sizes="[5, 10, 20]" layout="total, sizes, prev, pager, next"
      @size-change="loadData" @current-change="loadData"
    />

    <el-dialog :title="editing ? '编辑成绩' : '录入成绩'" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学生" prop="student"><el-input v-model="form.student" /></el-form-item>
        <el-form-item label="课程" prop="course"><el-input v-model="form.course" /></el-form-item>
        <el-form-item label="成绩"><el-input-number v-model="form.score" :min="0" :max="100" /></el-form-item>
        <el-form-item label="学期"><el-input v-model="form.semester" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '../utils/request.js'

const filterCourse = ref('')
const filterSemester = ref('')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const formRef = ref(null)
const form = ref({ student: '', course: '', score: 0, semester: '' })
const data = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const courseOptions = ref([])
const semesterOptions = ref([])

const rules = {
  student: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  course: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const params = new URLSearchParams({ page: page.value, pageSize: pageSize.value })
    if (filterCourse.value) params.set('course', filterCourse.value)
    if (filterSemester.value) params.set('semester', filterSemester.value)
    const res = await get(`/scores?${params}`)
    data.value = res.records
    total.value = res.total
  } catch (e) {
    ElMessage.error('加载成绩数据失败：' + e.message)
  } finally { loading.value = false }
}

async function loadOptions() {
  try {
    const res = await get('/scores/options')
    courseOptions.value = res.courses
    semesterOptions.value = res.semesters
  } catch { /* 忽略 */ }
}

function onFilterChange() { page.value = 1; loadData() }

function openDialog(row) {
  editing.value = row
  form.value = row ? { ...row } : { student: '', course: '', score: 0, semester: '' }
  dialogVisible.value = true
}

async function handleSave() {
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await put(`/scores/${editing.value.id}`, form.value)
      ElMessage.success('修改成功')
    } else {
      await post('/scores', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadData()
    await loadOptions()
  } catch (e) { ElMessage.error(e.message) } finally { saving.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该成绩记录吗？', '提示', { type: 'warning' })
    await del(`/scores/${row.id}`)
    ElMessage.success('删除成功')
    await loadData()
    await loadOptions()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(() => { loadData(); loadOptions() })
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; }
</style>
