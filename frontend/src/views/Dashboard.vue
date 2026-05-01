<template>
  <div>
    <div class="summary-grid">
      <div class="summary-card" v-for="item in summaryCards" :key="item.label">
        <div class="summary-card__label">{{ item.label }}</div>
        <div class="summary-card__value">{{ item.value }}</div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>出入库趋势</strong></div>
        </div>
        <div ref="trendRef" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <div class="page-toolbar">
          <div class="toolbar-left"><strong>库存分类占比</strong></div>
        </div>
        <div ref="pieRef" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import * as echarts from 'echarts'
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import request from '../utils/request'

const dashboard = ref({
  userCount: 0,
  goodsCount: 0,
  warehouseCount: 0,
  warningCount: 0,
  totalStock: 0,
  inboundAmount: 0,
  outboundAmount: 0
})
const statistics = ref({
  inboundTrend: [],
  outboundTrend: [],
  stockPie: []
})

const trendRef = ref()
const pieRef = ref()
let trendChart = null
let pieChart = null

const summaryCards = computed(() => [
  { label: '系统用户数', value: dashboard.value.userCount },
  { label: '商品总数', value: dashboard.value.goodsCount },
  { label: '仓库总数', value: dashboard.value.warehouseCount },
  { label: '库存预警数', value: dashboard.value.warningCount },
  { label: '当前库存总量', value: dashboard.value.totalStock },
  { label: '累计入库金额', value: Number(dashboard.value.inboundAmount || 0).toFixed(2) },
  { label: '累计出库金额', value: Number(dashboard.value.outboundAmount || 0).toFixed(2) }
])

const renderCharts = () => {
  if (!trendRef.value || !pieRef.value) return
  trendChart = trendChart || echarts.init(trendRef.value)
  pieChart = pieChart || echarts.init(pieRef.value)

  const monthSet = new Set()
  statistics.value.inboundTrend.forEach((item) => monthSet.add(item.month))
  statistics.value.outboundTrend.forEach((item) => monthSet.add(item.month))
  const months = Array.from(monthSet)

  const inboundMap = Object.fromEntries(statistics.value.inboundTrend.map((item) => [item.month, item.totalAmount]))
  const outboundMap = Object.fromEntries(statistics.value.outboundTrend.map((item) => [item.month, item.totalAmount]))

  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['入库金额', '出库金额'] },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    color: ['#4CAF50', '#E53935'],
    series: [
      {
        name: '入库金额',
        type: 'line',
        smooth: true,
        data: months.map((month) => inboundMap[month] || 0)
      },
      {
        name: '出库金额',
        type: 'line',
        smooth: true,
        data: months.map((month) => outboundMap[month] || 0)
      }
    ]
  })

  pieChart.setOption({
    tooltip: { trigger: 'item' },
    color: ['#2E7D32', '#4CAF50', '#81C784', '#A5D6A7', '#C8E6C9'],
    series: [
      {
        name: '库存分类',
        type: 'pie',
        radius: ['45%', '68%'],
        data: statistics.value.stockPie
      }
    ]
  })
}

const loadData = async () => {
  const [dashboardRes, statRes] = await Promise.all([
    request.get('/statistics/dashboard'),
    request.get('/statistics')
  ])
  dashboard.value = dashboardRes.data
  statistics.value = statRes.data
  await nextTick()
  renderCharts()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', renderCharts)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', renderCharts)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>
