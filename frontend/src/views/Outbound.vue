<template>
  <div class="page-card">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-button type="primary" color="#4CAF50" @click="openCreateDialog">新建出库单</el-button>
      </div>
      <div class="toolbar-right">
        <el-input v-model="query.keyword" placeholder="请输入出库单号" clearable style="width: 240px" @keyup.enter="loadOrders" />
        <el-button type="primary" color="#4CAF50" @click="loadOrders">搜索</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>
    </div>

    <el-table :data="tableData" border stripe>
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="orderNo" label="出库单号" width="180" />
      <el-table-column prop="warehouseName" label="仓库" width="140" />
      <el-table-column prop="operatorName" label="操作人" width="120" />
      <el-table-column prop="totalAmount" label="总金额" width="120" />
      <el-table-column prop="remark" label="备注" min-width="160" />
      <el-table-column prop="createdTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDetails(row)">查看明细</el-button>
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
        @current-change="loadOrders"
        @size-change="loadOrders"
      />
    </div>

    <el-dialog v-model="dialogVisible" title="新建出库单" width="900px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="出库仓库" prop="warehouseId">
              <el-select v-model="form.warehouseId" style="width: 100%">
                <el-option v-for="item in warehouseOptions" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作人" prop="operatorId">
              <el-select v-model="form.operatorId" style="width: 100%">
                <el-option v-for="item in userOptions" :key="item.id" :label="item.realName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" />
        </el-form-item>
      </el-form>

      <div class="page-toolbar">
        <div class="toolbar-left"><strong>出库明细</strong></div>
        <div class="toolbar-right">
          <el-button type="primary" color="#4CAF50" plain @click="addRow">新增明细</el-button>
        </div>
      </div>

      <el-table :data="form.details" border>
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <el-select v-model="row.goodsId" placeholder="选择商品" style="width: 100%" @change="handleGoodsChange(row)">
              <el-option v-for="item in goodsOptions" :key="item.id" :label="`${item.name}（库存:${item.stock}）`" :value="item.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="可用库存" width="110">
          <template #default="{ row }">
            <span>{{ findStock(row.goodsId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.price" :min="0" :precision="2" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="数量" width="140">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" style="width: 100%" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            {{ (Number(row.price || 0) * Number(row.quantity || 0)).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ $index }">
            <el-button link type="danger" @click="removeRow($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" color="#4CAF50" @click="submitForm">提交出库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="出库明细" width="760px">
      <el-table :data="detailData" border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="goodsName" label="商品名称" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="price" label="单价" width="120" />
        <el-table-column prop="subtotal" label="小计" width="120" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const currentUser = JSON.parse(localStorage.getItem('userInfo') || '{}')
const query = reactive({ page: 1, size: 10, keyword: '' })
const total = ref(0)
const tableData = ref([])
const warehouseOptions = ref([])
const goodsOptions = ref([])
const userOptions = ref([])
const detailData = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref()

const createEmptyForm = () => ({
  warehouseId: null,
  operatorId: currentUser.id || null,
  remark: '',
  details: [{ goodsId: null, price: 0, quantity: 1 }]
})

const form = reactive(createEmptyForm())

const rules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  operatorId: [{ required: true, message: '请选择操作人', trigger: 'change' }]
}

const loadBaseOptions = async () => {
  const [warehouseRes, goodsRes, userRes] = await Promise.all([
    request.get('/warehouses/all'),
    request.get('/goods/all'),
    request.get('/users', { params: { page: 1, size: 100 } })
  ])
  warehouseOptions.value = warehouseRes.data
  goodsOptions.value = goodsRes.data
  userOptions.value = userRes.data.list
}

const loadOrders = async () => {
  const res = await request.get('/outbounds', { params: query })
  tableData.value = res.data.list
  total.value = res.data.total
}

const resetQuery = () => {
  Object.assign(query, { page: 1, size: 10, keyword: '' })
  loadOrders()
}

const resetForm = () => {
  Object.assign(form, createEmptyForm())
}

const openCreateDialog = () => {
  resetForm()
  dialogVisible.value = true
}

const addRow = () => {
  form.details.push({ goodsId: null, price: 0, quantity: 1 })
}

const removeRow = (index) => {
  form.details.splice(index, 1)
  if (!form.details.length) {
    addRow()
  }
}

const handleGoodsChange = (row) => {
  const goods = goodsOptions.value.find((item) => item.id === row.goodsId)
  if (goods) {
    row.price = goods.price
  }
}

const findStock = (goodsId) => goodsOptions.value.find((item) => item.id === goodsId)?.stock || 0

const submitForm = async () => {
  await formRef.value.validate()
  for (const item of form.details) {
    if (!item.goodsId || !item.quantity || item.quantity <= 0) {
      ElMessage.error('请完善所有出库明细')
      return
    }
    if (item.quantity > findStock(item.goodsId)) {
      ElMessage.error('存在商品库存不足，请检查后再提交')
      return
    }
  }
  await request.post('/outbounds', form)
  ElMessage.success('出库成功')
  dialogVisible.value = false
  loadOrders()
  loadBaseOptions()
}

const showDetails = async (row) => {
  const res = await request.get(`/outbounds/${row.id}/details`)
  detailData.value = res.data
  detailVisible.value = true
}

loadBaseOptions()
loadOrders()
</script>
