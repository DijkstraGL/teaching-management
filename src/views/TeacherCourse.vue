<template>
  <el-card>
    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="教师管理" name="teachers">
        <div class="toolbar">
          <el-input v-model="teacherSearch" placeholder="搜索教师姓名" clearable style="width: 240px" @change="onTeacherSearch" />
          <el-button type="primary" @click="openTeacherDialog(null)">新增教师</el-button>
        </div>
        <el-table :data="teacherData" stripe border style="width: 100%; margin-top: 16px" v-loading="teacherLoading">
          <el-table-column prop="tno" label="工号" width="100" />
          <el-table-column prop="name" label="姓名" width="120" />
          <el-table-column prop="title" label="职称" width="120" />
          <el-table-column prop="course" label="所授课程" min-width="180" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openTeacherDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="handleTeacherDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-if="teacherTotal > 0" style="margin-top: 16px; justify-content: flex-end"
          v-model:current-page="teacherPage" v-model:page-size="teacherPageSize"
          :total="teacherTotal" :page-sizes="[5, 10, 20]" layout="total, sizes, prev, pager, next"
          @size-change="loadTeachers" @current-change="loadTeachers"
        />
      </el-tab-pane>

      <el-tab-pane label="课程管理" name="courses">
        <div class="toolbar">
          <el-input v-model="courseSearch" placeholder="搜索课程名称" clearable style="width: 240px" @change="onCourseSearch" />
          <el-button type="primary" @click="openCourseDialog(null)">新增课程</el-button>
        </div>
        <el-table :data="courseData" stripe border style="width: 100%; margin-top: 16px" v-loading="courseLoading">
          <el-table-column prop="cno" label="课程编号" width="100" />
          <el-table-column prop="name" label="课程名称" width="150" />
          <el-table-column prop="teacher" label="授课教师" width="120" />
          <el-table-column prop="hours" label="学时" width="80" />
          <el-table-column prop="time" label="上课时间" min-width="180" />
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openCourseDialog(row)">编辑</el-button>
              <el-button link type="danger" @click="handleCourseDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-if="courseTotal > 0" style="margin-top: 16px; justify-content: flex-end"
          v-model:current-page="coursePage" v-model:page-size="coursePageSize"
          :total="courseTotal" :page-sizes="[5, 10, 20]" layout="total, sizes, prev, pager, next"
          @size-change="loadCourses" @current-change="loadCourses"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="teacherEditing ? '编辑教师' : '新增教师'" v-model="teacherDialogVisible" width="500px">
      <el-form ref="teacherFormRef" :model="teacherForm" :rules="teacherRules" label-width="100px">
        <el-form-item label="工号" prop="tno"><el-input v-model="teacherForm.tno" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="teacherForm.name" /></el-form-item>
        <el-form-item label="职称">
          <el-select v-model="teacherForm.title" style="width: 100%">
            <el-option label="教授" value="教授" />
            <el-option label="副教授" value="副教授" />
            <el-option label="讲师" value="讲师" />
          </el-select>
        </el-form-item>
        <el-form-item label="所授课程"><el-input v-model="teacherForm.course" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="teacherDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="teacherSaving" @click="handleTeacherSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="courseEditing ? '编辑课程' : '新增课程'" v-model="courseDialogVisible" width="500px">
      <el-form ref="courseFormRef" :model="courseForm" :rules="courseRules" label-width="100px">
        <el-form-item label="课程编号" prop="cno"><el-input v-model="courseForm.cno" /></el-form-item>
        <el-form-item label="课程名称" prop="name"><el-input v-model="courseForm.name" /></el-form-item>
        <el-form-item label="授课教师"><el-input v-model="courseForm.teacher" /></el-form-item>
        <el-form-item label="学时"><el-input-number v-model="courseForm.hours" :min="1" :max="200" /></el-form-item>
        <el-form-item label="上课时间"><el-input v-model="courseForm.time" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="courseDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="courseSaving" @click="handleCourseSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '../utils/request.js'

const activeTab = ref('teachers')

// --- Teachers ---
const teacherSearch = ref('')
const teacherLoading = ref(false)
const teacherSaving = ref(false)
const teacherDialogVisible = ref(false)
const teacherEditing = ref(null)
const teacherFormRef = ref(null)
const teacherForm = ref({ tno: '', name: '', title: '讲师', course: '' })
const teacherData = ref([])
const teacherPage = ref(1)
const teacherPageSize = ref(10)
const teacherTotal = ref(0)

const teacherRules = {
  tno: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
}

async function loadTeachers() {
  teacherLoading.value = true
  try {
    const params = new URLSearchParams({ page: teacherPage.value, pageSize: teacherPageSize.value })
    if (teacherSearch.value) params.set('keyword', teacherSearch.value)
    const res = await get(`/teachers?${params}`)
    teacherData.value = res.records
    teacherTotal.value = res.total
  } catch (e) {
    ElMessage.error('加载教师数据失败：' + e.message)
  } finally { teacherLoading.value = false }
}

function onTeacherSearch() { teacherPage.value = 1; loadTeachers() }

function openTeacherDialog(row) {
  teacherEditing.value = row
  teacherForm.value = row ? { ...row } : { tno: '', name: '', title: '讲师', course: '' }
  teacherDialogVisible.value = true
}

async function handleTeacherSave() {
  try {
    await teacherFormRef.value.validate()
  } catch {
    return
  }
  teacherSaving.value = true
  try {
    if (teacherEditing.value) {
      await put(`/teachers/${teacherEditing.value.id}`, teacherForm.value)
      ElMessage.success('修改成功')
    } else {
      await post('/teachers', teacherForm.value)
      ElMessage.success('添加成功')
    }
    teacherDialogVisible.value = false
    await loadTeachers()
  } catch (e) { ElMessage.error(e.message) } finally { teacherSaving.value = false }
}

async function handleTeacherDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该教师吗？', '提示', { type: 'warning' })
    await del(`/teachers/${row.id}`)
    ElMessage.success('删除成功')
    await loadTeachers()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

// --- Courses ---
const courseSearch = ref('')
const courseLoading = ref(false)
const courseSaving = ref(false)
const courseDialogVisible = ref(false)
const courseEditing = ref(null)
const courseFormRef = ref(null)
const courseForm = ref({ cno: '', name: '', teacher: '', hours: 48, time: '' })
const courseData = ref([])
const coursePage = ref(1)
const coursePageSize = ref(10)
const courseTotal = ref(0)

const courseRules = {
  cno: [{ required: true, message: '请输入课程编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
}

async function loadCourses() {
  courseLoading.value = true
  try {
    const params = new URLSearchParams({ page: coursePage.value, pageSize: coursePageSize.value })
    if (courseSearch.value) params.set('keyword', courseSearch.value)
    const res = await get(`/courses?${params}`)
    courseData.value = res.records
    courseTotal.value = res.total
  } catch (e) {
    ElMessage.error('加载课程数据失败：' + e.message)
  } finally { courseLoading.value = false }
}

function onCourseSearch() { coursePage.value = 1; loadCourses() }

// 切换 tab 时懒加载数据
function onTabChange(name) {
  if (name === 'teachers' && teacherData.value.length === 0) loadTeachers()
  else if (name === 'courses' && courseData.value.length === 0) loadCourses()
}

function openCourseDialog(row) {
  courseEditing.value = row
  courseForm.value = row ? { ...row } : { cno: '', name: '', teacher: '', hours: 48, time: '' }
  courseDialogVisible.value = true
}

async function handleCourseSave() {
  try {
    await courseFormRef.value.validate()
  } catch {
    return
  }
  courseSaving.value = true
  try {
    if (courseEditing.value) {
      await put(`/courses/${courseEditing.value.id}`, courseForm.value)
      ElMessage.success('修改成功')
    } else {
      await post('/courses', courseForm.value)
      ElMessage.success('添加成功')
    }
    courseDialogVisible.value = false
    await loadCourses()
  } catch (e) { ElMessage.error(e.message) } finally { courseSaving.value = false }
}

async function handleCourseDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该课程吗？', '提示', { type: 'warning' })
    await del(`/courses/${row.id}`)
    ElMessage.success('删除成功')
    await loadCourses()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(() => { loadTeachers(); loadCourses() })
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
</style>
