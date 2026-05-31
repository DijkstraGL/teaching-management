<template>
  <el-card>
    <div class="toolbar">
      <div>
        <el-date-picker
          v-model="filterDate" type="date" placeholder="按日期筛选"
          value-format="YYYY-MM-DD" clearable style="width: 180px; margin-right: 12px"
          @change="onFilterChange"
        />
      </div>
      <el-button type="primary" @click="openDialog(null)">录入考勤</el-button>
    </div>

    <el-table :data="data" stripe border style="width: 100%; margin-top: 16px" v-loading="loading">
      <el-table-column prop="student" label="学生" width="100" />
      <el-table-column prop="course" label="课程" width="150" />
      <el-table-column prop="date" label="日期" width="130" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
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

    <el-dialog :title="editing ? '编辑考勤' : '录入考勤'" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学生" prop="student"><el-input v-model="form.student" /></el-form-item>
        <el-form-item label="课程" prop="course"><el-input v-model="form.course" /></el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="出勤" value="出勤" />
            <el-option label="迟到" value="迟到" />
            <el-option label="请假" value="请假" />
            <el-option label="缺勤" value="缺勤" />
          </el-select>
        </el-form-item>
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

const filterDate = ref('')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const formRef = ref(null)
const form = ref({ student: '', course: '', date: '', status: '出勤' })
const data = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const rules = {
  student: [{ required: true, message: '请输入学生姓名', trigger: 'blur' }],
  course: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    const params = new URLSearchParams({ page: page.value, pageSize: pageSize.value })
    if (filterDate.value) params.set('date', filterDate.value)
    const res = await get(`/attendance?${params}`)
    data.value = res.records
    total.value = res.total
  } catch (e) {
    ElMessage.error('加载考勤数据失败：' + e.message)
  } finally { loading.value = false }
}

function onFilterChange() { page.value = 1; loadData() }

function statusType(status) {
  return { '出勤': 'success', '迟到': 'warning', '请假': 'info', '缺勤': 'danger' }[status] || ''
}

function openDialog(row) {
  editing.value = row
  form.value = row ? { ...row } : { student: '', course: '', date: '', status: '出勤' }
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
      await put(`/attendance/${editing.value.id}`, form.value)
      ElMessage.success('修改成功')
    } else {
      await post('/attendance', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadData()
  } catch (e) { ElMessage.error(e.message) } finally { saving.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该考勤记录吗？', '提示', { type: 'warning' })
    await del(`/attendance/${row.id}`)
    ElMessage.success('删除成功')
    await loadData()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || '删除失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.toolbar { display: flex; justify-content: space-between; align-items: center; }
</style>
