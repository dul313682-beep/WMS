<template>
  <div>
    <div class="chart-grid">
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>入库金额折线图</strong></div>
        </div>
        <div ref="inboundRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>出库金额折线图</strong></div>
        </div>
        <div ref="outboundRef" class="chart-box"></div>
      </div>
    </div>

    <div style="height: 20px"></div>

    <div class="chart-grid">
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>库存分类饼图</strong></div>
        </div>
        <div ref="pieRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>库存预警列表</strong></div>
        </div>
        <el-table :data="warningGoods" border stripe height="320">
          <el-table-column prop="name" label="商品名称" />
          <el-table-column prop="category" label="分类" width="100" />
          <el-table-column prop="stock" label="库存" width="100">
            <template #default="{ row }">
              <span class="danger-text">{{ row.stock }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="warehouseName" label="仓库" width="120" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import request from '../utils/request'

const inboundRef = ref()
const outboundRef = ref()
const pieRef = ref()
const warningGoods = ref([])

let inboundChart = null
let outboundChart = null
let pieChart = null

const drawLine = (instance, title, data, color) => {
  instance.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: data.map((item) => item.month) },
    yAxis: { type: 'value' },
    color: [color],
    series: [
      {
        name: title,
        type: 'line',
        smooth: true,
        data: data.map((item) => item.totalAmount)
      }
    ]
  })
}

const loadData = async () => {
  const res = await request.get('/statistics')
  warningGoods.value = res.data.warningGoods
  await nextTick()

  inboundChart = inboundChart || echarts.init(inboundRef.value)
  outboundChart = outboundChart || echarts.init(outboundRef.value)
  pieChart = pieChart || echarts.init(pieRef.value)

  drawLine(inboundChart, '入库金额', res.data.inboundTrend, '#4CAF50')
  drawLine(outboundChart, '出库金额', res.data.outboundTrend, '#E53935')
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    color: ['#2E7D32', '#4CAF50', '#81C784', '#A5D6A7', '#C8E6C9'],
    series: [
      {
        type: 'pie',
        radius: '68%',
        data: res.data.stockPie
      }
    ]
  })
}

const resizeCharts = () => {
  inboundChart?.resize()
  outboundChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  inboundChart?.dispose()
  outboundChart?.dispose()
  pieChart?.dispose()
})
</script>
