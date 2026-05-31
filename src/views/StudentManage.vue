<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="search" placeholder="搜索学生姓名或学号" clearable style="width: 240px" @change="onSearch" />
        <el-button type="primary" @click="openDialog(null)">新增学生</el-button>
      </div>
      <el-table :data="data" stripe border style="width: 100%; margin-top: 16px" v-loading="loading">
        <el-table-column prop="sno" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="className" label="班级" min-width="200" />
        <el-table-column prop="phone" label="联系电话" width="140" />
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
    </el-card>

    <el-dialog :title="editing ? '编辑学生' : '新增学生'" v-model="dialogVisible" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学号" prop="sno"><el-input v-model="form.sno" /></el-form-item>
        <el-form-item label="姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别"><el-radio-group v-model="form.gender"><el-radio label="男">男</el-radio><el-radio label="女">女</el-radio></el-radio-group></el-form-item>
        <el-form-item label="班级"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.phone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put, del } from '../utils/request.js'

const search = ref('')
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const editing = ref(null)
const formRef = ref(null)
const form = ref({ sno: '', name: '', gender: '男', className: '', phone: '' })
const data = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const rules = {
  sno: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const params = new URLSearchParams({ page: page.value, pageSize: pageSize.value })
    if (search.value) params.set('keyword', search.value)
    const res = await get(`/students?${params}`)
    data.value = res.records
    total.value = res.total
  } catch (e) {
    ElMessage.error('加载学生数据失败：' + e.message)
  } finally {
    loading.value = false
  }
}

function onSearch() {
  page.value = 1
  loadData()
}

function openDialog(row) {
  editing.value = row
  form.value = row ? { ...row } : { sno: '', name: '', gender: '男', className: '', phone: '' }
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
      await put(`/students/${editing.value.id}`, form.value)
      ElMessage.success('修改成功')
    } else {
      await post('/students', form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await loadData()
  } catch (e) {
    ElMessage.error(e.message)
  } finally { saving.value = false }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该学生吗？', '提示', { type: 'warning' })
    await del(`/students/${row.id}`)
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
