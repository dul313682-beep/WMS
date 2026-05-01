<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" color="#4CAF50" @click="openDialog()">新增商品</el-button>
      </div>
      <div class="toolbar-right">
        <el-input v-model="query.keyword" placeholder="商品名称/分类" clearable style="width: 220px" @keyup.enter="loadData" />
        <el-input v-model="query.category" placeholder="分类筛选" clearable style="width: 180px" @keyup.enter="loadData" />
        <el-button type="primary" color="#4CAF50" @click="loadData">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="name" label="商品名称" min-width="140" />
      <el-table-column prop="category" label="商品分类" width="120" />
      <el-table-column prop="price" label="单价" width="100" />
      <el-table-column prop="stock" label="库存" width="100">
        <template #default="{ row }">
          <span :class="{ 'danger-text': row.stock < 10 }">{{ row.stock }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单位" width="90" />
      <el-table-column prop="warehouseName" label="所属仓库" width="140" />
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

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="商品分类" prop="category">
          <el-input v-model="form.category" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="所属仓库" prop="warehouseId">
          <el-select v-model="form.warehouseId" style="width: 100%">
            <el-option v-for="item in warehouseOptions" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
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

const query = reactive({ page: 1, size: 10, keyword: '', category: '' })
const total = ref(0)
const tableData = ref([])
const warehouseOptions = ref([])
const dialogVisible = ref(false)
const formRef = ref()

const createEmptyForm = () => ({
  id: null,
  name: '',
  category: '',
  price: 0,
  stock: 0,
  unit: '件',
  warehouseId: null
})

const form = reactive(createEmptyForm())

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请输入商品分类', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }]
}

const loadWarehouses = async () => {
  const res = await request.get('/warehouses/all')
  warehouseOptions.value = res.data
}

const loadData = async () => {
  const res = await request.get('/goods', { params: query })
  tableData.value = res.data.list
  total.value = res.data.total
}

const resetQuery = () => {
  Object.assign(query, { page: 1, size: 10, keyword: '', category: '' })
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
    await request.put(`/goods/${form.id}`, form)
    ElMessage.success('修改成功')
  } else {
    await request.post('/goods', form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确认删除该商品吗？', '提示', { type: 'warning' })
  await request.delete(`/goods/${id}`)
  ElMessage.success('删除成功')
  loadData()
}

loadWarehouses()
loadData()
</script>
