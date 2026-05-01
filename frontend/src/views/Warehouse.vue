<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" color="#4CAF50" @click="openDialog()">新增仓库</el-button>
      </div>
      <div class="toolbar-right">
        <el-input v-model="query.keyword" placeholder="仓库名称/地址" clearable style="width: 240px" @keyup.enter="loadData" />
        <el-button type="primary" color="#4CAF50" @click="loadData">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="name" label="仓库名称" width="160" />
      <el-table-column prop="address" label="仓库地址" min-width="220" />
      <el-table-column prop="manager" label="负责人" width="120" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="table-footer">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        background
        layout="total, prev, pager, next, sizes"
        :total="total"
        @current-change="loadData"
        @size-change="loadData"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑仓库' : '新增仓库'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="仓库名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="仓库地址" prop="address">
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="负责人" prop="manager">
          <el-input v-model="form.manager" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" color="#4CAF50" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const query = reactive({ page: 1, size: 10, keyword: '' })
const total = ref(0)
const tableData = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const createEmptyForm = () => ({
  id: null,
  name: '',
  address: '',
  manager: '',
  phone: ''
})

const form = reactive(createEmptyForm())

const rules = {
  name: [{ required: true, message: '请输入仓库名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入仓库地址', trigger: 'blur' }]
}

const loadData = async () => {
  const res = await request.get('/warehouses', { params: query })
  tableData.value = res.data.list
  total.value = res.data.total
}

const resetQuery = () => {
  Object.assign(query, { page: 1, size: 10, keyword: '' })
  loadData()
}

const resetForm = () => {
  Object.assign(form, createEmptyForm())
}

const openDialog = (row) => {
  resetForm()
  if (row) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  if (form.id) {
    await request.put(`/warehouses/${form.id}`, form)
    ElMessage.success('修改成功')
  } else {
    await request.post('/warehouses', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该仓库吗？', '提示', { type: 'warning' })
  await request.delete(`/warehouses/${id}`)
  ElMessage.success('删除成功')
  loadData()
}

loadData()
</script>
